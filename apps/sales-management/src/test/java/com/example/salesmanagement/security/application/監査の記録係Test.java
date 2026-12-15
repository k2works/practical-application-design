package com.example.salesmanagement.security.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.example.salesmanagement.security.domain.監査記録リポジトリ;
import com.example.salesmanagement.security.presentation.利用者の準備;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;

/** 業務の操作を監査ログに残す（US-25）。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("audit-actor")
@ExtendWith(OutputCaptureExtension.class)
class 監査の記録係Test {

    private final 記録の対象 対象 = new 記録の対象("顧客マスタ", UUID.randomUUID().toString());

    @Autowired
    private 監査の記録 記録;

    @Autowired
    private TransactionTemplate 業務のトランザクション;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ログインの記録 ログイン;

    @MockitoSpyBean
    private 監査記録リポジトリ 保管庫;

    @AfterEach
    void 設定を戻す() {
        jdbc.update("UPDATE \"監査対象設定\" SET \"記録する\" = TRUE");
    }

    @Test
    void 操作した利用者と対象と日時を残す() {
        利用者の準備.用意する(jdbc, "audit-actor", "有効", "店舗スタッフ");

        業務のトランザクション.executeWithoutResult(状態 -> 記録.記録する(監査操作.閲覧, 対象, "一覧から"));

        assertThat(残った記録()).singleElement().satisfies(行 -> assertThat(行)
                .containsEntry("ログインID", "audit-actor")
                .containsEntry("結果", "成功")
                .containsEntry("テーブル名", "顧客マスタ")
                .containsEntry("備考", "一覧から")
                .containsEntry("日時", "2030-04-01 10:00:00")
                .containsEntry("利用者あり", true));
    }

    @Test
    void 取り消された業務は残さない() {
        業務のトランザクション.executeWithoutResult(状態 -> {
            記録.記録する(監査操作.取消, 対象, null);
            状態.setRollbackOnly();
        });

        assertThat(残った記録()).isEmpty();
    }

    @Test
    void 記録しないと設定した操作は残さない() {
        jdbc.update("UPDATE \"監査対象設定\" SET \"記録する\" = FALSE WHERE CAST(\"操作\" AS VARCHAR) = '閲覧'");

        記録.記録する(監査操作.閲覧, 対象, null);

        assertThat(残った記録()).isEmpty();
    }

    @Test
    void 記録に失敗しても業務は成功し失敗がログに出る(CapturedOutput ログ) {
        doThrow(new DataAccessResourceFailureException("保存先がありません")).when(保管庫).記録する(any());

        String 結果 = 業務のトランザクション.execute(状態 -> {
            記録.記録する(監査操作.更新, 対象, null);
            return "業務の結果";
        });

        assertThat(結果).isEqualTo("業務の結果");
        assertThat(ログ).contains("ERROR", "監査ログの記録に失敗しました", "更新");
    }

    @Test
    void 想定外の失敗でも業務は成功する(CapturedOutput ログ) {
        doThrow(new IllegalStateException("想定外")).when(保管庫).記録する(any());

        記録.記録する(監査操作.更新, 対象, null);

        assertThat(ログ).contains("監査ログの記録に失敗しました");
    }

    @Test
    void 長すぎるログインIDの失敗も記録に残す() {
        String 長いID = "a".repeat(80);

        ログイン.断った(長いID, "利用できない利用者");

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"ログインID\" = ?",
                Integer.class, 長いID.substring(0, 50))).isEqualTo(1);
    }

    private List<Map<String, Object>> 残った記録() {
        return jdbc.queryForList(
                "SELECT \"ログインID\", \"結果\", \"テーブル名\", \"備考\","
                        + " FORMATDATETIME(\"操作日時\", 'yyyy-MM-dd HH:mm:ss') AS \"日時\","
                        + " \"利用者ID\" IS NOT NULL AS \"利用者あり\""
                        + " FROM \"監査ログデータ\" WHERE \"レコードID\" = ?",
                対象.レコードID());
    }
}
