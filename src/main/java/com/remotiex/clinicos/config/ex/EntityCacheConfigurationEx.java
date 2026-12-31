package com.remotiex.clinicos.config.ex;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;

/**
 * Keeps each database schema's cached entities apart in Redis.
 * <p>
 * Hibernate caches an entity as a bare list of its values. The cache outlives a release, and during one the old and
 * the new server share it. Without this, a server would read entries with another version's columns: an error at best,
 * a value in the wrong field at worst. A new column always comes with a new line in Liquibase's master file, so that
 * file names the schema. Entries under an older name expire by themselves.
 */
@Configuration
public class EntityCacheConfigurationEx {

    private static final String ENTITIES = "com.remotiex.clinicos.domain.";

    private final String prefix;

    public EntityCacheConfigurationEx() throws IOException {
        CRC32 checksum = new CRC32();
        checksum.update(new ClassPathResource("config/liquibase/master.xml").getContentAsByteArray());
        this.prefix = "schema-" + Long.toHexString(checksum.getValue());
    }

    /** The name of an entity's cache, for the current schema. */
    public String cacheName(Class<?> entity) {
        return prefix + "." + entity.getName();
    }

    @Bean
    public HibernatePropertiesCustomizer entityCachePrefix() {
        return properties -> properties.put(AvailableSettings.CACHE_REGION_PREFIX, prefix);
    }

    /** Runs after JHipster's own, which creates each entity's cache without the prefix. */
    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    public JCacheManagerCustomizer entityCaches(javax.cache.configuration.Configuration<Object, Object> settings) {
        return caches -> {
            List<String> names = new ArrayList<>();
            caches.getCacheNames().forEach(names::add);
            names
                .stream()
                .filter(name -> name.startsWith(ENTITIES))
                .map(name -> prefix + "." + name)
                .filter(name -> caches.getCache(name) == null)
                .forEach(name -> caches.createCache(name, settings));
        };
    }
}
