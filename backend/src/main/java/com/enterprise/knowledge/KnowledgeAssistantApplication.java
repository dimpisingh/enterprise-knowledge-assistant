package main.java.com.enterprise.knowledge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enterprise Knowledge Assistant - Application Entry Point
 *
 * <p>Design Decisions:
 * <ul>
 *   <li>{@code @SpringBootApplication} - Combines @Configuration, @EnableAutoConfiguration,
 *       and @ComponentScan. Scans from this package downward.</li>
 *   <li>{@code @EnableJpaAuditing} - Enables @CreatedDate, @LastModifiedDate,
 *       @CreatedBy, @LastModifiedBy on JPA entities automatically.</li>
 *   <li>{@code @EnableAsync} - Enables @Async for document processing pipeline.
 *       Document ingestion (text extraction → chunking → embedding) runs asynchronously
 *       to avoid blocking the HTTP request thread.</li>
 *   <li>{@code @EnableCaching} - Activates Spring's caching abstraction.
 *       Works with Caffeine (configured in CacheConfig) for in-memory caching.</li>
 *   <li>{@code @EnableScheduling} - Enables @Scheduled for analytics aggregation
 *       and cleanup jobs.</li>
 *   <li>{@code @ConfigurationPropertiesScan} - Auto-discovers @ConfigurationProperties
 *       classes without needing @EnableConfigurationProperties on each config class.</li>
 * </ul>
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
@EnableAsync
@EnableCaching
@EnableScheduling
@ConfigurationPropertiesScan
public class KnowledgeAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(KnowledgeAssistantApplication.class, args);
    }
}

