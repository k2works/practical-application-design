package com.example.accounting.security.datasource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import com.example.accounting.shared.記録の内容;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

/** 監査の記録が、H2 と PostgreSQL で同じに残り、同じに読める（US-26）。 */
interface 監査ログの契約 {

    操作者 経理 = new 操作者("keiri");
    監査の対象 科目 = new 監査の対象("勘定科目マスタ", "61110");

    監査ログ 監査();

    JdbcTemplate jdbcTemplate();

    TransactionTemplate 取引();

    @Test
    default void 誰がいつ何をしたかが残る() {
        残す(監査の記録.操作だけ(経理, 監査操作.確定, new 監査の対象("仕訳", "J-2027-000001")));

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', u."ログインID", a."ログインID", a."操作", a."結果", a."対象テーブル", a."対象キー",
                    COALESCE(a."変更ログID", 0), a."作成者")
                FROM "監査ログデータ" a JOIN "利用者マスタ" u ON u."利用者ID" = a."利用者ID"
                """, String.class)).isEqualTo("keiri/keiri/確定/成功/仕訳/J-2027-000001/0/keiri");
    }

    /** サーバーの時刻の設定が UTC でも、日本時間で残す。 */
    @Test
    default void 日時はどれも日本時間で残る() {
        残す(監査の記録.変更を含む(経理, 監査操作.登録, 科目, 変更の前後.新しく作った(new 記録の内容(Map.of("a", "b")))));

        LocalDateTime 今 = LocalDateTime.now(ZoneId.of("Asia/Tokyo"));
        assertThat(Stream.of("監査ログデータ", "変更ログ").flatMap(表 -> Stream.of("操作日時", "作成日時", "更新日時")
                .map(列 -> jdbcTemplate().queryForObject(
                        "SELECT \"" + 列 + "\" FROM \"" + 表 + "\"", LocalDateTime.class))))
                .hasSize(6).allSatisfy(日時 -> assertThat(日時).isCloseTo(今, within(1, ChronoUnit.MINUTES)));
    }

    @Test
    default void 変更の前後の値を_監査から結び付けて読める() {
        Map<String, String> 前 = Map.of("勘定科目名", "広告 \"見本\" \\ 費", "費用区分", "固定費");
        Map<String, String> 後 = Map.of("勘定科目名", "広告\n宣伝費", "費用区分", "変動費");
        残す(監査の記録.変更を含む(経理, 監査操作.変更, 科目, 変更の前後.変えた(new 記録の内容(前), new 記録の内容(後))));

        Map<String, Object> 行 = 変更ログ();
        assertThat(行).containsEntry("header", "勘定科目マスタ/61110/UPDATE/keiri/true");
        assertThat(読む(行.get("before"))).isEqualTo(前);
        assertThat(読む(行.get("after"))).isEqualTo(後);
    }

    @Test
    default void 新しく作った記録は_前の値を持たない() {
        Map<String, String> 後 = Map.of("勘定科目名", "広告宣伝費");
        残す(監査の記録.変更を含む(経理, 監査操作.登録, 科目, 変更の前後.新しく作った(new 記録の内容(後))));

        Map<String, Object> 行 = 変更ログ();
        assertThat(行).containsEntry("header", "勘定科目マスタ/61110/INSERT/keiri/true")
                .containsEntry("before", null);
        assertThat(読む(行.get("after"))).isEqualTo(後);
    }

    @Test
    default void 業務が失敗すると_記録も残らない() {
        var 記録 = 監査の記録.変更を含む(経理, 監査操作.登録, 科目, 変更の前後.新しく作った(new 記録の内容(Map.of("a", "b"))));
        var 取引 = 取引();
        assertThatThrownBy(() -> 取引.executeWithoutResult(状態 -> 残してから失敗する(記録)))
                .hasMessage("見本の失敗");

        assertThat(件数("監査ログデータ")).isZero();
        assertThat(件数("変更ログ")).isZero();
    }

    @Test
    default void 業務のトランザクションの外では残せない() {
        var 監査 = 監査();
        var 記録 = 監査の記録.操作だけ(経理, 監査操作.登録, 科目);
        assertThatThrownBy(() -> 監査.残す(記録)).isInstanceOf(IllegalTransactionStateException.class);
    }

    private void 残してから失敗する(監査の記録 記録) {
        監査().残す(記録);
        throw new IllegalStateException("見本の失敗");
    }

    private void 残す(監査の記録 記録) {
        取引().executeWithoutResult(状態 -> 監査().残す(記録));
    }

    private Map<String, Object> 変更ログ() {
        return jdbcTemplate().queryForMap("""
                SELECT CONCAT_WS('/', c."テーブル名", c."レコードキー", c."操作種別", c."操作者",
                           CASE WHEN c."操作日時" = a."操作日時" THEN 'true' ELSE 'false' END) AS "header",
                       CAST(c."操作前データ" AS VARCHAR) AS "before", CAST(c."操作後データ" AS VARCHAR) AS "after"
                FROM "監査ログデータ" a JOIN "変更ログ" c ON c."ログID" = a."変更ログID\"""");
    }

    private Integer 件数(String 表) {
        return jdbcTemplate().queryForObject("SELECT COUNT(*) FROM \"" + 表 + "\"", Integer.class);
    }

    private static Map<?, ?> 読む(Object json) {
        return JsonMapper.shared().readValue((String) json, Map.class);
    }
}
