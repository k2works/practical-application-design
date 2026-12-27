package com.example.accounting.journal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.ledger.application.残高の更新;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 残高まで書いた後に失敗しても、仕訳、番号、残高のどれも残らない。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳の確定の取り消しTest {

    private static final 操作者 経理 = new 操作者("keiri");

    /** 残高を本当に書いてから失敗する。 */
    @TestConfiguration
    static class 失敗する受け手の設定 {

        @Bean
        @Primary
        確定仕訳の受け手 失敗する受け手(残高の更新 残高, JdbcTemplate jdbcTemplate) {
            return (仕訳, 操作者) -> {
                残高.受け取る(仕訳, 操作者);
                throw new IllegalStateException(jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM \"月次勘定科目残高\"", Integer.class) + " 件の残高を書いた後の、見本の失敗");
            };
        }
    }

    @Autowired
    private 下書きの保存 保存;

    @Autowired
    private 仕訳の確定 確定;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 途中で失敗すると_どれも記録されない() {
        準備.用意する();
        仕訳ID 番号 = 保存.保存する(new 保存要求ID("save-1"), 仕訳の例.税込の売上("2027-04-10", 1_000), 経理)
                .下書き().番号();
        assertThatThrownBy(() -> 確定.確定する(番号, 1, new 確定要求ID("confirm-1"), 経理)).hasMessage("3 件の残高を書いた後の、見本の失敗");

        assertThat(件数("月次勘定科目残高")).isZero();
        assertThat(件数("採番履歴データ")).isZero();
        assertThat(監査の読み取り.すべて(jdbcTemplate)).noneMatch(行 -> 行.contains("/確定/"));
        assertThat(jdbcTemplate.queryForObject("SELECT \"仕訳状態\" FROM \"仕訳\"", String.class)).isEqualTo("下書き");
    }

    private Integer 件数(String 表) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"" + 表 + "\"", Integer.class);
    }
}
