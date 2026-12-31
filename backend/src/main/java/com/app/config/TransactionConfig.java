package com.app.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;

import jakarta.persistence.EntityManagerFactory;

@Configuration
public class TransactionConfig {

    /** 기본값. JPA와 MyBatis가 같은 DB 연결을 써서 함께 저장되고 함께 취소된다. */
    @Bean
    @Primary
    public JpaTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    /**
     * 약 정보 동기화 전용. 약 하나가 실패하면 그 약만 되돌리는 저장점(NESTED)이 필요한데,
     * JPA(Hibernate) 트랜잭션은 저장점을 지원하지 않는다. MyBatis만 쓰는 곳에서만 사용할 것.
     */
    @Bean
    public DataSourceTransactionManager jdbcTransactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
