package com.husj.general.talentohumano.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
@Slf4j
public class TalentoHumanoDataSourceConfig {

    @Value("${spring.datasource.external.jdbc-url}")
    private String externalUrl;

    @Value("${spring.datasource.external.username}")
    private String externalUser;

    @Value("${spring.datasource.external.password}")
    private String externalPassword;

    @Value("${spring.datasource.talentohumano-traza.jdbc-url}")
    private String trazaUrl;

    @Value("${spring.datasource.talentohumano-traza.username}")
    private String trazaUser;

    @Value("${spring.datasource.talentohumano-traza.password}")
    private String trazaPassword;

    @Bean
    public DataSource talentohumanoExternalDataSource() {
        log.info("Iniciando SQL Server datasource (talento humano): {}", externalUrl);
        return DataSourceBuilder.create()
                .url(externalUrl)
                .username(externalUser)
                .password(externalPassword)
                .driverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver")
                .build();
    }

    @Bean
    public JdbcTemplate talentohumanoExternalJdbcTemplate(@Qualifier("talentohumanoExternalDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public DataSource talentohumanoTrazaDataSource() {
        log.info("Iniciando PostgreSQL datasource (talento humano traza): {}", trazaUrl);
        return DataSourceBuilder.create()
                .url(trazaUrl)
                .username(trazaUser)
                .password(trazaPassword)
                .driverClassName("org.postgresql.Driver")
                .build();
    }

    @Bean
    public JdbcTemplate talentohumanoTrazaJdbcTemplate(@Qualifier("talentohumanoTrazaDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
