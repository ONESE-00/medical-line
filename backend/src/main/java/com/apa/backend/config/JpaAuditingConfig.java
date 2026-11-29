package com.apa.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Activates @CreatedDate / @LastModifiedDate population on BaseEntity. */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
