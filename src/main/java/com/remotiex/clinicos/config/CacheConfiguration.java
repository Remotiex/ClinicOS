package com.remotiex.clinicos.config;

import java.net.URI;
import java.util.concurrent.TimeUnit;
import javax.cache.configuration.MutableConfiguration;
import javax.cache.expiry.CreatedExpiryPolicy;
import javax.cache.expiry.Duration;
import org.hibernate.cache.jcache.ConfigSettings;
import org.redisson.Redisson;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.redisson.jcache.configuration.RedissonConfiguration;
import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Configuration;
import tech.jhipster.config.JHipsterProperties;

@Configuration
@EnableCaching
public class CacheConfiguration {

    @Bean
    public javax.cache.configuration.Configuration<Object, Object> jcacheConfiguration(JHipsterProperties jHipsterProperties) {
        MutableConfiguration<Object, Object> jcacheConfig = new MutableConfiguration<>();

        URI redisUri = URI.create(jHipsterProperties.getCache().getRedis().getServer()[0]);

        Config config = new Config();
        // Fix Hibernate lazy initialization https://github.com/jhipster/generator-jhipster/issues/22889
        config.setCodec(new org.redisson.codec.SerializationCodec());
        if (jHipsterProperties.getCache().getRedis().isCluster()) {
            ClusterServersConfig clusterServersConfig = config
                .useClusterServers()
                .setMasterConnectionPoolSize(jHipsterProperties.getCache().getRedis().getConnectionPoolSize())
                .setMasterConnectionMinimumIdleSize(jHipsterProperties.getCache().getRedis().getConnectionMinimumIdleSize())
                .setSubscriptionConnectionPoolSize(jHipsterProperties.getCache().getRedis().getSubscriptionConnectionPoolSize())
                .addNodeAddress(jHipsterProperties.getCache().getRedis().getServer());

            if (redisUri.getUserInfo() != null) {
                clusterServersConfig.setPassword(redisUri.getUserInfo().substring(redisUri.getUserInfo().indexOf(':') + 1));
            }
        } else {
            SingleServerConfig singleServerConfig = config
                .useSingleServer()
                .setConnectionPoolSize(jHipsterProperties.getCache().getRedis().getConnectionPoolSize())
                .setConnectionMinimumIdleSize(jHipsterProperties.getCache().getRedis().getConnectionMinimumIdleSize())
                .setSubscriptionConnectionPoolSize(jHipsterProperties.getCache().getRedis().getSubscriptionConnectionPoolSize())
                .setAddress(jHipsterProperties.getCache().getRedis().getServer()[0]);

            if (redisUri.getUserInfo() != null) {
                singleServerConfig.setPassword(redisUri.getUserInfo().substring(redisUri.getUserInfo().indexOf(':') + 1));
            }
        }
        jcacheConfig.setStatisticsEnabled(true);
        jcacheConfig.setExpiryPolicyFactory(
            CreatedExpiryPolicy.factoryOf(new Duration(TimeUnit.SECONDS, jHipsterProperties.getCache().getRedis().getExpiration()))
        );
        return RedissonConfiguration.fromInstance(Redisson.create(config), jcacheConfig);
    }

    @Bean
    public HibernatePropertiesCustomizer hibernatePropertiesCustomizer(javax.cache.CacheManager cm) {
        return hibernateProperties -> hibernateProperties.put(ConfigSettings.CACHE_MANAGER, cm);
    }

    @Bean
    public JCacheManagerCustomizer cacheManagerCustomizer(javax.cache.configuration.Configuration<Object, Object> jcacheConfiguration) {
        return cm -> {
            createCache(cm, com.remotiex.clinicos.repository.UserRepository.USERS_BY_LOGIN_CACHE, jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.repository.UserRepository.USERS_BY_EMAIL_CACHE, jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.User.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.Authority.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.User.class.getName() + ".authorities", jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.UserProfile.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.Clinic.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ClinicMember.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.PatientAccount.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.PatientProfile.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ShiftTemplate.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ShiftInstance.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.Booking.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.BookingEvent.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.WaitlistEntry.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubstitutionOffer.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ServiceItem.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.BookingLine.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.CompensationAgreement.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.LedgerAccount.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.LedgerTransaction.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.LedgerEntry.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.DayClose.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.Payment.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.Receipt.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.PaymentComplaint.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ClinicPolicy.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ClinicMessage.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ExternalLocation.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.Operation.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.AuditLog.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubscriptionPlan.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.ClinicSubscription.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubscriptionInvoice.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubscriptionPayment.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubscriptionEvent.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubscriptionCard.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.PaymobAttempt.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.PaymobCallback.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.Notice.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.NoticeRead.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.AppRelease.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubscriptionPlanVersion.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.PlanEntitlement.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.EntitlementOverride.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.FeatureSwitch.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.FeatureSwitchClinic.class.getName(), jcacheConfiguration);
            createCache(cm, com.remotiex.clinicos.domain.SubscriptionSettings.class.getName(), jcacheConfiguration);
            // jhipster-needle-redis-add-entry
        };
    }

    private void createCache(
        javax.cache.CacheManager cm,
        String cacheName,
        javax.cache.configuration.Configuration<Object, Object> jcacheConfiguration
    ) {
        javax.cache.Cache<Object, Object> cache = cm.getCache(cacheName);
        if (cache != null) {
            cache.clear();
        } else {
            cm.createCache(cacheName, jcacheConfiguration);
        }
    }
}
