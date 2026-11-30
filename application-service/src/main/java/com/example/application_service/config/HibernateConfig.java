package com.example.application_service;

import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.hibernate.HibernateTransactionManager;
import org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@PropertySource("classpath:database.properties")
@EnableTransactionManagement
public class HibernateConfig {

    private static final String LIQUIBASE_CHANGELOG = "classpath:db/changelog/master-changelog.xml";
    private static final String LIQUIBASE_BEAN_NAME = "liquibase";
    private static final String ENTITIES_PACKAGE = "com.example.application_service.entity";
    private static final String DIALECT_KEY = "hibernate.dialect";
    private static final String SHOW_SQL_KEY = "hibernate.show_sql";
    private static final String DDL_AUTO_KEY = "hibernate.hbm2ddl.auto";

    @Value("${db.driver}")
    private String driverClassName;

    @Value("${db.url}")
    private String databaseUrl;

    @Value("${db.username}")
    private String databaseUsername;

    @Value("${db.password}")
    private String databasePassword;

    @Value("${hibernate.dialect}")
    private String hibernateDialect;

    @Value("${hibernate.show_sql}")
    private String hibernateShowSql;

    @Value("${hibernate.hbm2ddl.auto}")
    private String hibernateDdlAuto;

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(driverClassName);
        dataSource.setUrl(databaseUrl);
        dataSource.setUsername(databaseUsername);
        dataSource.setPassword(databasePassword);
        return dataSource;
    }

    @Bean
    public SpringLiquibase liquibase(DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setChangeLog(LIQUIBASE_CHANGELOG);
        liquibase.setDataSource(dataSource);
        return liquibase;
    }

    @Bean
    @DependsOn(LIQUIBASE_BEAN_NAME)
    public LocalSessionFactoryBean sessionFactory(DataSource dataSource) {
        LocalSessionFactoryBean sessionFactory = new LocalSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        sessionFactory.setPackagesToScan(ENTITIES_PACKAGE);
        sessionFactory.setHibernateProperties(buildHibernateProperties());
        return sessionFactory;
    }

    @Bean
    public PlatformTransactionManager transactionManager(LocalSessionFactoryBean sessionFactory) {
        HibernateTransactionManager transactionManager = new HibernateTransactionManager();
        transactionManager.setSessionFactory(sessionFactory.getObject());
        return transactionManager;
    }

    private Properties buildHibernateProperties() {
        Properties properties = new Properties();
        properties.setProperty(DIALECT_KEY, hibernateDialect);
        properties.setProperty(SHOW_SQL_KEY, hibernateShowSql);
        properties.setProperty(DDL_AUTO_KEY, hibernateDdlAuto);
        return properties;
    }
}
