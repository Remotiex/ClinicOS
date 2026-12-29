package com.remotiex.clinicos.service.ex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Posts to a server of its own, never to Slack. */
class SlackSenderExTest {

    private final BlockingQueue<String> received = new LinkedBlockingQueue<>();
    private HttpServer server;
    private SlackSenderEx slack;
    private volatile int answer = 200;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/hook", exchange -> {
            received.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(answer, -1);
            exchange.close();
        });
        server.start();
        slack = new SlackSenderEx(new SlackPropertiesEx("http://localhost:" + server.getAddress().getPort() + "/hook"));
    }

    @AfterEach
    void stop() throws InterruptedException {
        server.stop(0);
        slack.stop();
    }

    @Test
    void sendsOnlyOnceTheChangeIsCommitted() throws InterruptedException {
        TransactionSynchronizationManager.initSynchronization();
        try {
            slack.send("عيادة \"النور\"\n• Amount: 5");
            assertThat(received.poll(300, TimeUnit.MILLISECONDS)).isNull();
            TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
        assertThat(received.poll(5, TimeUnit.SECONDS)).isEqualTo("{\"text\":\"عيادة \\\"النور\\\"\\n• Amount: 5\"}");
    }

    @Test
    void aRefusedMessageStopsNothing() throws InterruptedException {
        answer = 500;
        slack.send("first");
        slack.send("second");
        assertThat(received.poll(5, TimeUnit.SECONDS)).contains("first");
        assertThat(received.poll(5, TimeUnit.SECONDS)).contains("second");
    }

    @Test
    void withoutAnAddressNothingIsSent() {
        assertThat(new SlackSenderEx(new SlackPropertiesEx(" ")).enabled()).isFalse();
        assertThat(new SlackPropertiesEx(null).enabled()).isFalse();
        assertThatThrownBy(() -> new SlackPropertiesEx("hooks.slack.com/x")).isInstanceOf(IllegalStateException.class);
        assertThat(new SlackPropertiesEx("https://hooks.test/secret").toString()).doesNotContain("secret");
    }

    @Test
    void aNameCannotMentionPeopleOrAddLines() {
        assertThat(SlackSenderEx.escape("A & <!channel>\n• Amount: 9")).isEqualTo("A &amp; &lt;!channel&gt; • Amount: 9");
    }
}
