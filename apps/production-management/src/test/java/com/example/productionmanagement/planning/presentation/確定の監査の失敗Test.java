package com.example.productionmanagement.planning.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 業務の監査ログは、業務の保存が終わった後に、別の接続で書く（NFR-A-21）。 */
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
@WithMockUser(username = "admin", roles = "生産管理課")
class 確定の監査の失敗Test {

    private static final String 業務の書き込み = """
            UPDATE "単位マスタ" SET "更新者" = 'audit-test' WHERE "単位コード" = 'PCS'""";

    @Autowired
    private 監査の記録 監査;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource 業務の接続;

    @Autowired
    private PlatformTransactionManager 取引の管理;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 取り消した操作は残らず_終わった操作だけが残る() {
        取引().executeWithoutResult(取引 -> {
            監査.確定した(new 監査の対象("検証", "取消"), null);
            取引.setRollbackOnly();
        });
        // 接続の返し忘れがあれば、2 本しかない接続がなくなって止まる。
        for (int 回 = 0; 回 < 3; 回++) {
            取引().executeWithoutResult(取引 -> 監査.確定した(new 監査の対象("検証", "確定"), "備考"));
        }

        assertThat(残った数("取消")).isZero();
        assertThat(残った数("確定")).isEqualTo(3);
    }

    @Test
    void 監査ログに書けなくても業務は成功し_失敗はログに残る(CapturedOutput 出力) {
        取引().executeWithoutResult(取引 -> {
            jdbcTemplate.update(業務の書き込み);
            監査.確定した(new 監査の対象("検証", "x".repeat(101)), null);
        });

        assertThat(jdbcTemplate.queryForObject("""
                SELECT "更新者" FROM "単位マスタ" WHERE "単位コード" = 'PCS'""", String.class)).isEqualTo("audit-test");
        assertThat(出力).contains("ERROR", "監査ログの記録に失敗しました");
    }

    @Test
    void 業務の接続を使い切っていても書ける() throws SQLException {
        try (Connection 一 = 業務の接続.getConnection(); Connection 二 = 業務の接続.getConnection();
                Connection 三 = 業務の接続.getConnection(); Statement 文 = 一.createStatement()) {
            文.execute("SELECT 1");
            assertThat(二.isValid(1) && 三.isValid(1)).isTrue();

            取引().executeWithoutResult(取引 -> 監査.確定した(new 監査の対象("検証", "混雑"), null));
        }
        assertThat(残った数("混雑")).isEqualTo(1);
    }

    @Test
    void 取引の外では使えない() {
        監査の対象 対象 = new 監査の対象("検証", "取引の外");

        assertThatThrownBy(() -> 監査.確定した(対象, null)).isInstanceOf(IllegalStateException.class);
    }

    private TransactionTemplate 取引() {
        return new TransactionTemplate(取引の管理);
    }

    private Integer 残った数(String 番号) {
        return jdbcTemplate.queryForObject("""
                SELECT count(*) FROM "監査ログデータ" WHERE "テーブル名" = '検証' AND "レコードID" = ? AND "ログインID" = 'admin'""",
                Integer.class, 番号);
    }
}
