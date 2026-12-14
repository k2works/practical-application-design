package com.example.salesmanagement;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.database.SalesDatabase;
import java.util.UUID;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@Tag("postgres")
@SpringBootTest
class SalesManagementApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    private static final String PASSWORD = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", SalesDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    @Test
    void アプリケーション用の利用者でDBに接続して起動する() {
        assertThat(jdbcTemplate.queryForObject("SELECT current_user", String.class))
                .isEqualTo(SalesDatabase.APP_USER);
        assertThat(sqlSessionFactory).isNotNull();
    }

    @Test
    void アプリケーション用の利用者で初期パスワードを残せる() {
        String hash = jdbcTemplate.queryForObject(
                "SELECT \"パスワードハッシュ\" FROM \"利用者マスタ\" WHERE \"ログインID\" = 'staff'", String.class);

        assertThat(hash).startsWith("{bcrypt}");
    }
}
