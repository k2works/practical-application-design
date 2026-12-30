package com.example.productionmanagement.demand.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.受注の用意;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = {"営業", "生産管理課"})
class 販売予測と需要計画Test {

    /** DB は共有なので、テストごとに別の名前を使う。 */
    private final String 目印 = "D" + UUID.randomUUID().toString().substring(0, 7);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String 顧客;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    /** 2039 年 12 月の週次発注の顧客と製品。受注の用意は、受注日が 2039 年 12 月の受注を 1 件作る。 */
    @BeforeEach
    void 顧客と製品を用意する() {
        受注の用意.製品と受注(jdbcTemplate, 目印, "製品 " + 目印, "2039-12-28");
        顧客 = jdbcTemplate.queryForObject("SELECT \"取引先コード\" FROM \"受注データ\" WHERE \"受注番号\" = ?",
                String.class, "SO-" + 目印);
        jdbcTemplate.update("""
                INSERT INTO "顧客別製品コード" ("取引先コード", "顧客側製品コード", "品目コード", "作成者", "更新者")
                VALUES (?, ?, ?, 'test', 'test')""", 顧客, "X-" + 目印, 目印);
    }

    @Tag("US-40-AC1")
    @Tag("US-40-AC2")
    @Tag("US-40-AC4")
    @Test
    void 予測を取り込んで需要計画を確定し_改訂されると分かる() throws Exception {
        取り込む("X-" + 目印 + ",2039-03,100").andExpect(redirectedUrl("/demand/forecasts"));
        assertThat(画面("/demand/plans")).contains("製品 " + 目印, "100 個");

        確定する("90", 0, 100).andExpect(redirectedUrl("/demand/plans"));
        確定する("80", 0, 100).andExpect(status().isConflict());
        assertThat(画面("/demand/plans")).contains("2039-03-07 23 個");

        取り込む("X-" + 目印 + ",2039-03,120").andExpect(redirectedUrl("/demand/forecasts"));
        assertThat(画面("/demand/plans")).contains("120 個", "確定の後で予測が改訂されました");
        // 改訂の前に開いた画面からの確定は、見ていない予測を見たことにしないで断る。
        確定する("100", 1, 100).andExpect(status().isConflict());
    }

    @Tag("US-40-AC1")
    @Test
    void 誤りのある行があれば_取り込まない() throws Exception {
        String 画面 = 取り込む("X-" + 目印 + ",2039-03,100\nなし,2039-13,1")
                .andExpect(status().isUnprocessableContent()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        assertThat(画面).contains("顧客側製品コード なし に対応する製品がありません");
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"販売予測明細データ\" WHERE \"品目コード\" = ?",
                Integer.class, 目印)).isZero();
    }

    @Tag("US-41-AC1")
    @Tag("US-41-AC2")
    @Test
    void 週次発注の累計が予測を超えると_需要計画と取込の画面に警告を出す() throws Exception {
        jdbcTemplate.update("""
                UPDATE "受注データ" SET "発注方式" = '週次発注', "発注日" = DATE '2039-12-05'
                WHERE "受注番号" = ?""", "SO-" + 目印);
        取り込む("X-" + 目印 + ",2039-12,1").andExpect(redirectedUrl("/demand/forecasts"));

        String 警告 = "の 製品 " + 目印 + " は、2039-12 の発注の累計";
        assertThat(画面("/demand/plans")).contains(警告);
        assertThat(画面("/imports")).contains(警告);
    }

    @Tag("US-42-AC1")
    @Tag("US-42-AC2")
    @Tag("US-42-AC3")
    @Test
    void ロットの残りと確定した需要から設備の週の負荷を出し_超過を示す() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "設備マスタ" ("設備コード", "設備名", "工程コード", "段取あり", "作成者", "更新者")
                VALUES (?, ?, 'PRESS', TRUE, 'test', 'test')""", 目印, "機械 " + 目印);
        jdbcTemplate.update("""
                UPDATE "工程表" SET "基準加工数" = 10, "段取時間" = 240 WHERE "品目コード" = ? AND "工順" = 1""", 目印);
        jdbcTemplate.update("""
                INSERT INTO "工程表設備" ("品目コード", "工順", "設備コード", "作成者", "更新者")
                VALUES (?, 1, ?, 'test', 'test')""", 目印, 目印);
        jdbcTemplate.update("""
                INSERT INTO "作業指示データ" ("作業指示番号", "作業指示日", "品目コード", "作業指示数", "場所コード",
                        "作成者", "更新者")
                SELECT ?, DATE '2039-03-01', ?, 30, "場所コード", 'test', 'test'
                FROM "工程マスタ" WHERE "工程コード" = 'PRESS'""", "WO-" + 目印, 目印);
        jdbcTemplate.update("""
                INSERT INTO "作業指示明細データ" ("作業指示番号", "工順", "工程コード", "予定日", "作成者", "更新者")
                VALUES (?, 1, 'PRESS', DATE '2039-03-08', 'test', 'test')""", "WO-" + 目印);
        取り込む("X-" + 目印 + ",2039-03,300").andExpect(redirectedUrl("/demand/forecasts"));
        確定する("300", 0, 300).andExpect(redirectedUrl("/demand/plans"));

        String 画面 = 画面("/demand/capacity");

        // 3/7 の週は、ロット 30 個（3 日と段取 0.5 日）と、残り 270 個の 1 週分 68 個（6.8 日と段取 0.5 日）。
        assertThat(行(画面, "2039-03-07")).contains("10.8 日", "能力超過");
        assertThat(行(画面, "2039-03-28")).contains("7.2 日");
        assertThat(画面).contains("含まれていない工程があります");
    }

    private String 行(String 画面, String 週) {
        return Stream.of(画面.split("<tr>"))
                .filter(一つ -> 一つ.contains(週) && 一つ.contains("機械 " + 目印))
                .findFirst().orElse("");
    }

    @Tag("US-40-AC1")
    @Test
    void 同じ製品の顧客側コードは月ごとに足し_同じ画面の2度目の送信は断る() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO "顧客別製品コード" ("取引先コード", "顧客側製品コード", "品目コード", "作成者", "更新者")
                VALUES (?, ?, ?, 'test', 'test')""", 顧客, "Y-" + 目印, 目印);
        String 要求 = UUID.randomUUID().toString();

        取り込む("X-" + 目印 + ",2039-03,100\nY-" + 目印 + ",2039-03,50", 要求)
                .andExpect(redirectedUrl("/demand/forecasts"));
        取り込む("X-" + 目印 + ",2039-03,999", 要求).andExpect(status().isConflict());

        assertThat(jdbcTemplate.queryForList(
                "SELECT \"数量\" FROM \"販売予測明細データ\" WHERE \"品目コード\" = ?", Integer.class, 目印))
                .containsExactly(150);
    }

    private ResultActions 取り込む(String 明細) throws Exception {
        return 取り込む(明細, UUID.randomUUID().toString());
    }

    private ResultActions 取り込む(String 明細, String 要求) throws Exception {
        byte[] 内容 = ("顧客側製品コード,対象月,数量\n" + 明細).getBytes(StandardCharsets.UTF_8);
        return mvc.perform(multipart("/demand/forecasts")
                .file(new MockMultipartFile("file", "forecast.csv", "text/csv", 内容))
                .param("customer", 顧客).param("requestId", 要求).with(csrf()));
    }

    private ResultActions 確定する(String 数量, int 版, int 予測数) throws Exception {
        return mvc.perform(post("/demand/plans/" + 目印 + "/2039-03-01").with(csrf()).param("quantity", 数量)
                .param("version", String.valueOf(版)).param("forecast", String.valueOf(予測数)));
    }

    private String 画面(String 場所) throws Exception {
        return mvc.perform(get(場所)).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
    }
}
