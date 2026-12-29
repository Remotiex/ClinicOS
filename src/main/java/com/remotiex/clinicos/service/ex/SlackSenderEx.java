package com.remotiex.clinicos.service.ex;

import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Posts text to the team's Slack channel, in the background and only once the change it is about is committed. A
 * message that can't be sent is logged and dropped: nothing in ClinicOS depends on Slack.
 */
@Component
public class SlackSenderEx {

    private static final Logger LOG = LoggerFactory.getLogger(SlackSenderEx.class);

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static final int TOO_MANY = 429;
    private static final int MAX_WAITING = 500;

    /** Slack takes about one message a second for a channel. */
    private static final Duration PAUSE = Duration.ofMillis(1100);

    private final SlackPropertiesEx slack;
    private final RestClient http;
    /** One thread, so that messages arrive in order and spaced out. */
    private final ThreadPoolExecutor worker;

    public SlackSenderEx(SlackPropertiesEx slack) {
        this.slack = slack;
        SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(5));
        requests.setReadTimeout(Duration.ofSeconds(10));
        this.http = RestClient.builder().requestFactory(requests).build();
        this.worker = new ThreadPoolExecutor(1, 1, 1, TimeUnit.MINUTES, new LinkedBlockingQueue<>(MAX_WAITING), task -> {
            Thread thread = new Thread(task, "slack");
            thread.setDaemon(true);
            return thread;
        });
        this.worker.allowCoreThreadTimeOut(true);
    }

    public boolean enabled() {
        return slack.enabled();
    }

    /** @param text in Slack's format; pass anything a person typed through {@link #escape} first */
    public void send(String text) {
        if (!enabled()) {
            return;
        }
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            queue(text);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    queue(text);
                }
            }
        );
    }

    /** Keeps a name from becoming a link or a mention of the whole channel, or from adding lines of its own. */
    public static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replaceAll("\\s+", " ").trim();
    }

    private void queue(String text) {
        try {
            worker.execute(() -> post(text));
        } catch (RejectedExecutionException e) {
            LOG.warn("Dropped a Slack message: too many are waiting");
        }
    }

    private void post(String text) {
        try {
            try {
                request(text);
            } catch (RestClientResponseException e) {
                if (e.getStatusCode().value() != TOO_MANY) {
                    throw e;
                }
                Thread.sleep(Duration.ofSeconds(30));
                request(text);
            }
            Thread.sleep(PAUSE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RestClientResponseException e) {
            LOG.warn("Slack refused a message with status {}", e.getStatusCode().value());
        } catch (RuntimeException e) {
            // Not the message: it repeats the address, which is a secret.
            LOG.warn("Could not reach Slack: {}", e.getClass().getSimpleName());
        }
    }

    private void request(String text) {
        http.post()
            .uri(slack.webhookUrl())
            .contentType(MediaType.APPLICATION_JSON)
            .body(JSON.writeValueAsString(Map.of("text", text)))
            .retrieve()
            .toBodilessEntity();
    }

    @PreDestroy
    void stop() throws InterruptedException {
        worker.shutdown();
        if (!worker.awaitTermination(5, TimeUnit.SECONDS)) {
            worker.shutdownNow();
        }
    }
}
