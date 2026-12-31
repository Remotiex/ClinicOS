package com.remotiex.clinicos.config.ex;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.IntegrationTest;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.metamodel.EntityType;
import javax.cache.CacheManager;
import org.hibernate.annotations.Cache;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Tests run without Hibernate's cache, so this checks what it would use. */
@IntegrationTest
class EntityCacheConfigurationExIT {

    @Autowired
    private EntityCacheConfigurationEx configuration;

    @Autowired
    private CacheManager caches;

    @Autowired
    private EntityManagerFactory entities;

    @Test
    void everyCachedEntityHasACacheOfItsOwnSchema() {
        String prefix = String.valueOf(entities.getProperties().get("hibernate.cache.region_prefix"));
        assertThat(prefix).matches("schema-[0-9a-f]+");
        assertThat(entities.getMetamodel().getEntities())
            .extracting(EntityType::getJavaType)
            .filteredOn(type -> type.isAnnotationPresent(Cache.class))
            .hasSizeGreaterThan(30)
            .allSatisfy(type -> {
                assertThat(configuration.cacheName(type)).isEqualTo(prefix + "." + type.getName());
                assertThat(caches.getCache(configuration.cacheName(type))).isNotNull();
            });
    }
}
