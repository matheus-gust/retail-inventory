package com.mssys.retail.command.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = {"com.mssys.retail.command"})
@EntityScan(basePackages = {"com.mssys.retail.command"})
public class JpaConfig { }