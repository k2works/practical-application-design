package com.example.productionmanagement.metrics.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.出荷待ちの用意;
import com.example.productionmanagement.database.受注の用意;
import com.example.productionmanagement.database.確定したロットの用意;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** 受注を絞り込み、引当と出荷の予定を確かめる（US-10、S-04）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "sales", roles = "営業")
class 受注一覧Test {

    /** DB は共有なので、テストごとに別の顧客、製品、受注を使う。納期は 2039-12-28。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);
    private final String 受注 = "SO-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Tag("US-10-AC2")
    @Test
    void 計画していない明細は_一覧でも詳細でも未計画と出る() throws Exception {
        受注の用意.製品と受注(jdbcTemplate, 目印, "製品 " + 目印, "2039-12-28");

        assertThat(行(絞り込み(""))).isEqualTo("2039-12-28 " + 受注 + "-1 卸売企業 " + 目印 + " 製品 " + 目印
                + " 100 0 0 受注済 未計画");
        assertThat(画面("/orders/" + 受注 + "/1")).contains("未計画です", "卸売企業の倉庫").doesNotContain("<h2");
    }

    @Test
    void 計画した明細は_最後の工程の予定日と_工程ごとの予定と実績が出る() throws Exception {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, LocalDate.of(2039, 2, 7));
        状態にする("計画済");

        assertThat(行(絞り込み("&status=計画済"))).endsWith("100 0 0 計画済 生産完了予定 2039-02-09");
        assertThat(文字だけ(画面("/orders/" + 受注 + "/1"))).contains("ロット LT-" + 目印, "100 個、指示済",
                "プレス加工 2039-02-07", "未完了").doesNotContain("未計画です");

        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, "LT-" + 目印);
        assertThat(文字だけ(画面("/orders/" + 受注 + "/1"))).contains("仕上完了", "100 個").doesNotContain("未完了");

        jdbcTemplate.update("""
                UPDATE "作業指示明細データ" SET "予定日" = NULL, "設備コード" = NULL, "段取順" = NULL
                WHERE "作業指示番号" = ? AND "工順" = 2""", "LT-" + 目印);
        assertThat(行(絞り込み(""))).endsWith("計画済 日程未定");
        assertThat(文字だけ(画面("/orders/" + 受注 + "/1"))).contains("製品部品組付 未定 未定");
    }

    @Tag("US-10-AC1")
    @Test
    void 引当から納品まで_引当数と出荷済数と見込みが変わる() throws Exception {
        出荷待ちの用意.引当済の受注明細(jdbcTemplate, 目印);
        assertThat(行(絞り込み(""))).endsWith("100 100 0 引当済 出荷指示待ち");

        String 出荷 = 出荷待ちの用意.出荷を指示する(jdbcTemplate, 目印);
        assertThat(行(絞り込み(""))).endsWith("100 100 0 出荷指示済 出荷予定 2039-12-26");

        納品済にする(出荷);
        assertThat(行(絞り込み("&status=納品済"))).endsWith("100 0 100 納品済 納品 2039-12-27");
        assertThat(行(絞り込み("&status=すべて"))).contains(受注);
        assertThat(画面("/orders?customer=" + 目印)).contains("条件に合う受注明細は、ありません");
    }

    @Tag("US-10-AC1")
    @ParameterizedTest
    @CsvSource({
        "customer=%s, true", "product=%s, true", "customer=なし, false", "customer=%s&product=なし, false",
        "customer=%s&from=2039-12-28&to=2039-12-28, true", "customer=%s&from=2039-12-29, false",
        "customer=%s&to=2039-12-27, false", "customer=%s&status=受注済, true", "customer=%s&status=計画済, false"
    })
    void 顧客_製品_納期_状態で絞り込める(String 条件, boolean 出る) throws Exception {
        受注の用意.製品と受注(jdbcTemplate, 目印, "製品 " + 目印, "2039-12-28");

        assertThat(画面("/orders?" + 条件.formatted(目印)).contains(受注)).isEqualTo(出る);
    }

    @Test
    void 納期の早い順に並ぶ() throws Exception {
        受注の用意.製品と受注(jdbcTemplate, 目印, "製品 " + 目印, "2039-12-28");
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "作成者", "更新者")
                VALUES (?, 2, ?, ?, 100, '2039-12-01', 1, 'test', 'test')""", 受注, 目印, 目印);

        assertThat(絞り込み("")).containsSubsequence(受注 + "-2", 受注 + "-1");
    }

    @Test
    void 条件に誤りがあれば_理由を出して入力を残す() throws Exception {
        mvc.perform(get("/orders").param("customer", 目印).param("from", "2039-12-28").param("to", "2039-12-27"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("納期の終わりには、始まり以後の日付を入力してください")))
                .andExpect(content().string(containsString("value=\"2039-12-28\"")));
        mvc.perform(get("/orders").param("status", "なし")).andExpect(status().isUnprocessableContent());
    }

    @Test
    void ない受注明細は開けない() throws Exception {
        受注の用意.製品と受注(jdbcTemplate, 目印, "製品 " + 目印, "2039-12-28");

        mvc.perform(get("/orders/" + 受注 + "/2")).andExpect(status().isNotFound());
        mvc.perform(get("/orders/SO-NONE/1")).andExpect(status().isNotFound());
    }

    @Tag("US-14-AC4")
    @Tag("US-32-AC1")
    @Tag("US-32-AC2")
    @Tag("US-32-AC3")
    @Test
    @WithAnonymousUser
    void 未ログインでは開けない() throws Exception {
        mvc.perform(get("/orders")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/orders/SO-NONE/1")).andExpect(redirectedUrl("/login"));
    }

    private void 状態にする(String 状態) {
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = CAST(? AS "受注明細ステータス") WHERE "受注番号" = ?""", 状態, 受注);
    }

    private void 納品済にする(String 出荷) {
        jdbcTemplate.update("""
                UPDATE "出荷データ" SET "ステータス" = '納品済', "出荷日" = '2039-12-26', "納品日" = '2039-12-27',
                                        "納品要求ID" = gen_random_uuid() WHERE "出荷番号" = ?""", 出荷);
        jdbcTemplate.update("UPDATE \"出荷明細データ\" SET \"実績数量\" = \"指示数量\" WHERE \"出荷番号\" = ?", 出荷);
        jdbcTemplate.update("""
                INSERT INTO "在庫受払データ" ("在庫ID", "受払連番", "受払区分", "在庫増減数", "引当増減数", "受払日時",
                                              "受注引当ID", "出荷明細ID", "作成者", "更新者")
                SELECT h."在庫ID", 3, '出荷', -100, -100, now(), h."ID", d."ID", 'test', 'test'
                FROM "出荷明細データ" d JOIN "受注引当データ" h ON h."ID" = d."受注引当ID"
                WHERE d."出荷番号" = ?""", 出荷);
        状態にする("納品済");
    }

    private String 絞り込み(String ほかの条件) throws Exception {
        return 画面("/orders?customer=" + 目印 + ほかの条件);
    }

    /** 表の本体を、タグを除いて 1 行の文字にする。 */
    private static String 行(String 本文) {
        return 文字だけ(本文.substring(本文.indexOf("<tbody>"), 本文.indexOf("</tbody>")));
    }

    private static String 文字だけ(String 本文) {
        return 本文.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").strip();
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
}
