package org.springframework.data.jpa.repository.query;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.data.jpa.repository.Query;

/**
 * Spring Data parses every query while the server starts. One with nested brackets can fill hundreds of MB, more than
 * production has, and the server then never starts. It is in this package because Spring's parser isn't public.
 */
class QueryCostExTest {

    private static final long LIMIT_MB = 700;

    @Test
    void noQueryIsExpensiveToParse() throws Exception {
        List<String> expensive = new ArrayList<>();
        int checked = 0;
        var metadata = new CachingMetadataReaderFactory();
        for (Resource file : new PathMatchingResourcePatternResolver().getResources(
            "classpath*:com/remotiex/clinicos/repository/**/*.class"
        )) {
            Class<?> type = Class.forName(metadata.getMetadataReader(file).getClassMetadata().getClassName());
            for (Method method : type.getDeclaredMethods()) {
                Query query = method.getAnnotation(Query.class);
                if (query == null || query.nativeQuery() || query.value().isBlank()) {
                    continue;
                }
                checked++;
                long mb = megabytesToParse(query.value());
                if (mb > LIMIT_MB) {
                    expensive.add(type.getSimpleName() + "." + method.getName() + " needs " + mb + " MB");
                }
            }
        }
        assertThat(checked).isGreaterThan(100);
        assertThat(expensive).as("remove brackets around conditions, see SetupProgressRepositoryEx").isEmpty();
    }

    private static long megabytesToParse(String query) {
        ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
        HqlParser parser = new HqlParser(new CommonTokenStream(new HqlLexer(CharStreams.fromString(query))));
        parser.removeErrorListeners();
        // What the parser learned from other queries would hide the cost.
        parser.getInterpreter().clearDFA();
        long before = threads.getCurrentThreadAllocatedBytes();
        parser.start();
        return (threads.getCurrentThreadAllocatedBytes() - before) >> 20;
    }
}
