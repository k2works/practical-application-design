package com.example.productionmanagement;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class ProductionManagementApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", ProductionDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> ProductionDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> ProductionDatabase.APP_PASSWORD);
    }

    @Test
    void アプリケーション用の利用者でDBに接続して起動する() {
        assertThat(jdbcTemplate.queryForObject("SELECT current_user", String.class))
                .isEqualTo(ProductionDatabase.APP_USER);
        assertThat(sqlSessionFactory).isNotNull();
    }
}
