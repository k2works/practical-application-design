package com.example.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.database.AccountingDatabase;
import java.util.UUID;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@Tag("postgres")
@SpringBootTest
class AccountingApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    private static final String PASSWORD = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
        registry.add("accounting.initial-passwords.sekinin", () -> PASSWORD);
    }

    /** 起動時の初期パスワードは初回の変更を求める。同じ DB を使うほかのテストには残さない。 */
    @AfterEach
    void 初回の設定を戻す() {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"初回設定済\" = TRUE WHERE \"ログインID\" = 'sekinin'");
    }

    @Test
    void アプリケーション用の利用者でDBに接続して起動する() {
        assertThat(jdbcTemplate.queryForObject("SELECT current_user", String.class))
                .isEqualTo(AccountingDatabase.APP_USER);
        assertThat(sqlSessionFactory).isNotNull();
    }

    @Test
    void アプリケーション用の利用者で初期パスワードを残せる() {
        String hash = jdbcTemplate.queryForObject(
                "SELECT \"パスワードハッシュ\" FROM \"利用者マスタ\" WHERE \"ログインID\" = 'sekinin'", String.class);

        assertThat(hash).startsWith("{bcrypt}");
    }
}
