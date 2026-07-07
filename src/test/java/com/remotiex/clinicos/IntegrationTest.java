package com.remotiex.clinicos;

import com.remotiex.clinicos.config.AsyncSyncConfiguration;
import com.remotiex.clinicos.config.DatabaseTestcontainer;
import com.remotiex.clinicos.config.ElasticsearchTestConfiguration;
import com.remotiex.clinicos.config.ElasticsearchTestContainer;
import com.remotiex.clinicos.config.JacksonConfiguration;
import com.remotiex.clinicos.config.RedisTestContainer;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        ClinicosApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        com.remotiex.clinicos.config.JacksonHibernateConfiguration.class,
        ElasticsearchTestConfiguration.class,
    }
)
@ImportTestcontainers({ { DatabaseTestcontainer.class, ElasticsearchTestContainer.class }, RedisTestContainer.class })
public @interface IntegrationTest {}
