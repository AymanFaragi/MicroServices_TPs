package com.example.servicecommandes;

import com.atomikos.icatch.jta.UserTransactionImp;
import com.atomikos.icatch.jta.UserTransactionManager;
import com.atomikos.jdbc.AtomikosDataSourceBean;
import com.atomikos.jms.AtomikosConnectionFactoryBean;
import org.h2.jdbcx.JdbcDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jms.XAConnectionFactoryWrapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.jta.JtaTransactionManager;

import jakarta.transaction.TransactionManager;
import jakarta.transaction.UserTransaction;

import javax.sql.DataSource;

@Configuration
public class JtaConfig {

    @Bean(initMethod = "init", destroyMethod = "close")
    UserTransactionManager atomikosTransactionManager() {
        UserTransactionManager manager = new UserTransactionManager();
        manager.setForceShutdown(false);
        return manager;
    }

    @Bean
    UserTransaction userTransaction() throws Exception {
        UserTransactionImp userTransaction = new UserTransactionImp();
        userTransaction.setTransactionTimeout(300);
        return userTransaction;
    }

    @Bean
    JtaTransactionManager transactionManager(UserTransaction userTransaction, TransactionManager atomikosTransactionManager) {
        return new JtaTransactionManager(userTransaction, atomikosTransactionManager);
    }

    @Bean
    XAConnectionFactoryWrapper xaConnectionFactoryWrapper() {
        return xaConnectionFactory -> {
            AtomikosConnectionFactoryBean connectionFactory = new AtomikosConnectionFactoryBean();
            connectionFactory.setUniqueResourceName("jmsStock");
            connectionFactory.setXaConnectionFactory(xaConnectionFactory);
            connectionFactory.setMaxPoolSize(5);
            return connectionFactory;
        };
    }

    @Bean
    @Primary
    DataSource commandesDb() {
        return xaDataSource("commandesDb");
    }

    @Bean
    DataSource stockDb() {
        return xaDataSource("stockDb");
    }

    @Bean
    @Primary
    JdbcTemplate commandesJdbc(DataSource commandesDb) {
        return new JdbcTemplate(commandesDb);
    }

    @Bean
    JdbcTemplate stockJdbc(@Qualifier("stockDb") DataSource stockDb) {
        return new JdbcTemplate(stockDb);
    }

    private static AtomikosDataSourceBean xaDataSource(String nom) {
        JdbcDataSource h2 = new JdbcDataSource();
        h2.setURL("jdbc:h2:mem:" + nom + ";DB_CLOSE_DELAY=-1");
        h2.setUser("sa");
        AtomikosDataSourceBean dataSource = new AtomikosDataSourceBean();
        dataSource.setUniqueResourceName(nom);
        dataSource.setXaDataSource(h2);
        dataSource.setMaxPoolSize(10);
        return dataSource;
    }
}
