package com.example.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 公開するデモ環境の安全な設定は、環境変数の打ち忘れに頼らず、プロファイルが持つ（ADR-011）。 */
@SpringBootTest
@ActiveProfiles("demo")
class DemoProfileTest {

    @Autowired
    private Environment environment;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void クッキーはHTTPSだけで送り_前段のヘッダーを使う() {
        assertThat(environment.getProperty("server.servlet.session.cookie.secure")).isEqualTo("true");
        assertThat(environment.getProperty("server.forward-headers-strategy")).isEqualTo("native");
    }

    @Test
    void 初期パスワードを渡さなければ_作らずログインできないままにする() {
        List<String> ハッシュ = jdbcTemplate.queryForList(
                "SELECT \"パスワードハッシュ\" FROM \"利用者マスタ\"", String.class);

        assertThat(ハッシュ).isNotEmpty().containsOnly("!");
    }
}
