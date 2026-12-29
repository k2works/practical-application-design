package com.example.productionmanagement.metrics.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.出荷待ちの用意;
import com.example.productionmanagement.database.確定したロットの用意;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** 進捗ボード、工程実績日報、納期遵守率を確かめる（US-32、34）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "planner", roles = "生産管理課")
class 進捗と指標Test {

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String ロット = "LT-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Tag("US-24-AC3")
    @Tag("US-32-AC2")
    @Test
    void 予定日を過ぎた工程は_遅れと示し_完了すれば消える() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2020, 1, 6));

        assertThat(文字だけ(画面(ボード("2020-01-08")))).contains("対象週 2020-01-06 から 2020-01-12", "遅れ 3 件",
                ロット, "1 プレス加工", "未着手 （遅れ）");

        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, ロット);
        assertThat(文字だけ(画面(ボード("2020-01-08")))).contains("遅れなし", "100 個 完了").doesNotContain("（遅れ）");
        assertThat(画面(ボード("2020-01-15"))).contains("この条件の工程は、ありません");
        assertThat(表の本体(画面(ボード("2020-01-08") + "&machine=" + 目印 + "-ASM"))).contains("2 製品部品組付")
                .doesNotContain("1 プレス加工");
    }

    @Tag("US-18-AC2")
    @Test
    void 加工数が足りない完了は_一部完了の遅れで_次の工程の期待数は前の加工数になる() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        完了(1, 90);

        assertThat(文字だけ(画面(ボード("2039-02-07")))).contains("100 個 90 個 一部完了 （遅れ）", "90 個 未着手", "遅れ 1 件");
    }

    @Tag("US-32-AC4")
    @Test
    void 残りを分けたロットは_後の工程の予定の数もロット数量までになる() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        完了(1, 100);
        完了(2, 90);
        jdbcTemplate.update("UPDATE \"作業指示データ\" SET \"作業指示数\" = 90 WHERE \"作業指示番号\" = ?", ロット);

        assertThat(文字だけ(画面(ボード("2039-02-07")))).contains("90 個 90 個 完了", "遅れなし")
                .doesNotContain("一部完了");
    }

    @Tag("US-34-AC1")
    @Tag("US-34-AC2")
    @Test
    void 工程実績日報は_その日に完了した加工数と段取時間を出す() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        完了(1, 90);

        assertThat(文字だけ(画面("/progress/daily-report?date=" + LocalDate.now()))).contains(ロット, "プレス加工 90 個 5 分");
        assertThat(画面("/progress/daily-report?date=2001-01-01")).contains("この日の完了の実績は、ありません");
        mvc.perform(get("/progress/daily-report?date=x")).andExpect(status().isUnprocessableContent());
        mvc.perform(get("/progress?date=x")).andExpect(status().isUnprocessableContent());
    }

    @Test
    @WithMockUser(username = "president", roles = "社長")
    void 納期遵守率は_遅れた明細と理由を出す() throws Exception {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        String 出荷 = 出荷待ちの用意.出荷を指示する(jdbcTemplate, 目印);
        String 条件 = "/indicators?date=2039-12-01&customer=" + 目印;
        assertThat(画面(条件)).contains("納品済の受注明細は、ありません");

        jdbcTemplate.update("""
                UPDATE "出荷データ" SET "ステータス" = '納品済', "出荷日" = '2039-12-29', "納品日" = '2039-12-30',
                                        "遅延理由" = '車両の手配', "納品要求ID" = gen_random_uuid()
                WHERE "出荷番号" = ?""", 出荷);
        jdbcTemplate.update("UPDATE \"出荷明細データ\" SET \"実績数量\" = \"指示数量\" WHERE \"出荷番号\" = ?", 出荷);
        jdbcTemplate.update("UPDATE \"受注明細データ\" SET \"ステータス\" = '納品済' WHERE \"受注番号\" = ?", "SO-" + 目印);

        assertThat(文字だけ(画面(条件))).contains("0.0 %", "1 件中、遅延 1 件", "SO-" + 目印 + "-1", "2039-12-28 2039-12-30 車両の手配");
        assertThat(画面(条件 + "&unit=week")).contains("納品済の受注明細は、ありません");
        mvc.perform(get("/indicators?date=x")).andExpect(status().isUnprocessableContent());
    }

    @Test
    @WithMockUser(username = "president", roles = "社長")
    void 納期を過ぎて納品していない明細も_指標に出る() throws Exception {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        String 条件 = "/indicators?date=2039-12-01&customer=" + 目印;
        assertThat(画面(条件)).contains("納期を過ぎて納品していない受注明細は、ありません");

        jdbcTemplate.update("UPDATE \"受注明細データ\" SET \"納期\" = DATE '2020-01-06' WHERE \"受注番号\" = ?",
                "SO-" + 目印);

        assertThat(文字だけ(画面(条件))).contains("SO-" + 目印 + "-1", "2020-01-06")
                .doesNotContain("納期を過ぎて納品していない受注明細は、ありません");
    }

    @Test
    @WithMockUser(username = "president", roles = "社長")
    void 分けて納品した明細は_最後の納品日で遅れを判定する() throws Exception {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        String 出荷 = 出荷待ちの用意.出荷を指示する(jdbcTemplate, 目印);
        納品を記録する(出荷, "2039-12-27", 40);
        jdbcTemplate.update("""
                INSERT INTO "出荷データ" ("出荷番号", "取引先コード", "納品先番号", "出荷予定日", "指示要求ID", "作成者", "更新者")
                VALUES (?, ?, 1, '2039-12-29', gen_random_uuid(), 'test', 'test')""", 出荷 + "-2", 目印);
        jdbcTemplate.update("""
                INSERT INTO "出荷明細データ" ("出荷番号", "出荷行番号", "受注明細ID", "受注引当ID", "品目コード", "指示数量",
                                              "作成者", "更新者")
                SELECT ?, 1, "受注明細ID", "受注引当ID", "品目コード", 60, 'test', 'test'
                FROM "出荷明細データ" WHERE "出荷番号" = ?""", 出荷 + "-2", 出荷);
        納品を記録する(出荷 + "-2", "2039-12-30", 60);
        jdbcTemplate.update("UPDATE \"受注明細データ\" SET \"ステータス\" = '納品済' WHERE \"受注番号\" = ?", "SO-" + 目印);

        assertThat(文字だけ(画面("/indicators?date=2039-12-01&customer=" + 目印)))
                .contains("0.0 %", "1 件中、遅延 1 件", "2039-12-28 2039-12-30");
    }

    @Tag("US-22-AC5")
    @Test
    void 遅れロットを選ぶと_受注明細と不足数と後続工程が出て_間に合わなければ納期リスクにする() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        完了(1, 90);
        受注を対応させる(LocalDate.of(2039, 12, 1), "A");
        受注を対応させる(LocalDate.of(2039, 2, 1), "B");

        assertThat(文字だけ(画面("/progress/lots/" + ロット))).contains("不足数: 10 個", "OD-A-" + 目印 + "-1",
                "2039-11-29 なし", "2039-01-30 納期リスク", "2 製品部品組付");
        mvc.perform(get("/progress/lots/none")).andExpect(status().isNotFound());
    }

    @Test
    void 指標は_月末の在庫の推移と_段取時間の平均を出す() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        完了(1, 90);
        完了(2, 90);
        jdbcTemplate.update("""
                INSERT INTO "在庫情報" ("場所コード", "品目コード", "作業指示番号", "在庫開始日", "作成者", "更新者")
                VALUES ('WH-PRODUCT', ?, ?, CURRENT_DATE, 'test', 'test')""", 目印, ロット);
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                                              "作成者", "更新者")
                SELECT "ID", 1, '移行', 70, 0, now(), 'test', 'test' FROM "在庫情報" WHERE "品目コード" = ?""", 目印);
        String 今月 = YearMonth.now().toString();

        String 指標 = 文字だけ(画面("/indicators"));
        assertThat(指標).contains("製品在庫の推移", "段取時間の推移", 今月, 目印, "製品 " + 目印 + " - - - - - 70",
                "設備 " + 目印 + " PRESS / 製品 " + 目印 + " 5.0 - - - - - 5.0");
        assertThat(画面("/indicators?date=2001-01-15")).contains("この期間の段取時間の記録は、ありません");
    }

    @Test
    void 訂正や手直しの実績は_受注と進捗の加工数に二重に足さない() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        受注を対応させる(LocalDate.of(2039, 12, 1), "A");
        完了(1, 90);
        jdbcTemplate.update("""
                INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数",
                        "発生日時", "入力日時", "担当者コード", "確定要求ID", "訂正元実績ID", "訂正理由", "作成者", "更新者")
                SELECT "実績番号" || '-C', "作業指示番号", "工順", 2, "実績区分", 80, "発生日時", now(), "担当者コード",
                       gen_random_uuid(), "ID", '数え違い', 'test', 'test'
                FROM "工程実績データ" WHERE "実績番号" = ?""", ロット + "-1");
        jdbcTemplate.update("""
                INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数",
                        "発生日時", "入力日時", "担当者コード", "確定要求ID", "手直し", "作成者", "更新者")
                SELECT "実績番号" || '-R', "作業指示番号", "工順", 3, "実績区分", 10, "発生日時", now(), "担当者コード",
                       gen_random_uuid(), TRUE, 'test', 'test'
                FROM "工程実績データ" WHERE "実績番号" = ?""", ロット + "-1");

        assertThat(文字だけ(画面(ボード("2039-02-07")))).contains("100 個 80 個 一部完了");
        assertThat(文字だけ(画面("/orders/OD-A-" + 目印 + "/1"))).contains("80 個").doesNotContain("180 個");
    }

    private void 納品を記録する(String 出荷, String 納品日, int 数量) {
        jdbcTemplate.update("""
                UPDATE "出荷データ" SET "ステータス" = '納品済', "出荷日" = CAST(? AS DATE), "納品日" = CAST(? AS DATE),
                                        "納品要求ID" = gen_random_uuid() WHERE "出荷番号" = ?""", 納品日, 納品日, 出荷);
        jdbcTemplate.update("UPDATE \"出荷明細データ\" SET \"実績数量\" = ? WHERE \"出荷番号\" = ?", 数量, 出荷);
    }

    private void 受注を対応させる(LocalDate 納期, String 区別) {
        String 顧客 = 区別 + 目印;
        jdbcTemplate.update("""
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                VALUES (?, ?, '得意先', 'test', 'test')""", 顧客, 顧客);
        jdbcTemplate.update("""
                INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "納品リードタイム日数", "作成者", "更新者")
                VALUES (?, 1, '倉庫', 2, 'test', 'test')""", 顧客);
        jdbcTemplate.update("""
                INSERT INTO "顧客マスタ" ("取引先コード", "顧客区分", "発注方式", "納期条件区分", "納期日数",
                                          "既定納品先番号", "作成者", "更新者")
                VALUES (?, '卸売企業', '月次依頼', '納品指定日', NULL, 1, 'test', 'test')""", 顧客);
        jdbcTemplate.update("""
                INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "作成者", "更新者")
                VALUES (?, ?, DATE '2026-01-05', '月次依頼', 'test', 'test')""", "OD-" + 区別 + "-" + 目印, 顧客);
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                            "納品先番号", "作成者", "更新者")
                SELECT ?, 1, ?, "品目コード", 50, ?, 1, 'test', 'test' FROM "作業指示データ" WHERE "作業指示番号" = ?""",
                "OD-" + 区別 + "-" + 目印, 顧客, 納期, ロット);
        jdbcTemplate.update("""
                INSERT INTO "作業指示受注対応データ" ("作業指示番号", "受注明細ID", "対応数量", "作成者", "更新者")
                SELECT ?, "ID", 50, 'test', 'test' FROM "受注明細データ" WHERE "受注番号" = ?""",
                ロット, "OD-" + 区別 + "-" + 目印);
    }

    private void 完了(int 工順, int 加工数) {
        jdbcTemplate.update("""
                INSERT INTO "工程実績データ" ("実績番号", "作業指示番号", "工順", "実績連番", "実績区分", "加工数", "段取時間",
                                              "発生日時", "入力日時", "担当者コード", "確定要求ID", "作成者", "更新者")
                VALUES (?, ?, ?, 1, '完了', ?, 5, CAST(? AS TIMESTAMP), now(), ?, gen_random_uuid(), 'test', 'test')""",
                ロット + "-" + 工順, ロット, 工順, 加工数, LocalDate.now() + " 00:00:00", "WK-" + 目印);
    }

    private String ボード(String 日) {
        return "/progress?date=" + 日 + "&product=" + 目印;
    }

    /** 選択肢の名前を含めないように、表の中だけを見る。 */
    private static String 表の本体(String 本文) {
        return 文字だけ(本文.substring(本文.indexOf("<tbody>"), 本文.indexOf("</tbody>")));
    }

    private static String 文字だけ(String 本文) {
        return 本文.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").strip();
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
}
