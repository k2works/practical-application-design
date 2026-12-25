package com.example.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 起動時に、渡された初期パスワードをハッシュにして残す。 */
@SpringBootTest(properties = "accounting.initial-passwords-random=false")
@ActiveProfiles("dev")
class InitialPasswordTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
    }

    @Test
    void 渡された利用者はハッシュで照合でき_渡されない利用者は未設定のまま() {
        assertThat(PasswordEncoderFactories.createDelegatingPasswordEncoder().matches(PASSWORD, ハッシュ("keiri")))
                .isTrue();
        assertThat(ハッシュ("sekinin")).isEqualTo("!");
    }

    private String ハッシュ(String loginId) {
        return jdbcTemplate.queryForObject(
                "SELECT \"パスワードハッシュ\" FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", String.class, loginId);
    }
}
