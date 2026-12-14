package com.husj.general.traslados.config;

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
public class TrasladosDataSourceConfig {

    @Value("${spring.datasource.external.jdbc-url}")
    private String externalUrl;

    @Value("${spring.datasource.external.username}")
    private String externalUser;

    @Value("${spring.datasource.external.password}")
    private String externalPassword;

    @Value("${spring.datasource.quitados.jdbc-url}")
    private String quitadosUrl;

    @Value("${spring.datasource.quitados.username}")
    private String quitadosUser;

    @Value("${spring.datasource.quitados.password}")
    private String quitadosPassword;

    @Bean
    public DataSource trasladosExternalDataSource() {
        log.info("Iniciando SQL Server datasource (traslados): {}", externalUrl);
        return DataSourceBuilder.create()
                .url(externalUrl)
                .username(externalUser)
                .password(externalPassword)
                .driverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver")
                .build();
    }

    @Bean
    public JdbcTemplate trasladosExternalJdbcTemplate(@Qualifier("trasladosExternalDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public DataSource trasladosQuitadosDataSource() {
        log.info("Iniciando PostgreSQL datasource (traslados quitados): {}", quitadosUrl);
        return DataSourceBuilder.create()
                .url(quitadosUrl)
                .username(quitadosUser)
                .password(quitadosPassword)
                .driverClassName("org.postgresql.Driver")
                .build();
    }

    @Bean
    public JdbcTemplate trasladosQuitadosJdbcTemplate(@Qualifier("trasladosQuitadosDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
