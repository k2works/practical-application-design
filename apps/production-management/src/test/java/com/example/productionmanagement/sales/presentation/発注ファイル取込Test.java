package com.example.productionmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.List;
import java.sql.PreparedStatement;
import java.sql.Connection;
import com.example.productionmanagement.sales.domain.取込リポジトリ;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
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

/** X 社の発注ファイルを確かめて取り込む（US-07、08、S-03）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "sales", roles = "営業")
@ExtendWith(OutputCaptureExtension.class)
class 発注ファイル取込Test {

    @Autowired
    private 取込リポジトリ 取込の保管庫;

    private final String 目印 = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 週次発注の顧客と_製品の対応を用意する() {
        jdbcTemplate.update("""
                INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                VALUES (?, ?, '得意先', 'test', 'test')""", 目印, "量販 " + 目印);
        jdbcTemplate.update("""
                INSERT INTO "納品先マスタ" ("取引先コード", "納品先番号", "納品先名", "納品リードタイム日数", "作成者", "更新者")
                VALUES (?, 1, 'センター', 1, 'test', 'test')""", 目印);
        jdbcTemplate.update("""
                INSERT INTO "顧客マスタ" ("取引先コード", "顧客区分", "発注方式", "納期条件区分", "納期日数",
                                          "既定納品先番号", "作成者", "更新者")
                VALUES (?, 'X社PB', '週次発注', '発注日起算', 7, 1, 'test', 'test')""", 目印);
        for (int 番号 = 1; 番号 <= 3; 番号++) {
            jdbcTemplate.update("""
                    INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード",
                                              "作成者", "更新者")
                    VALUES (?, ?, '製品', 'プレス加工製品', 'アルミニウム', 'PCS', 'test', 'test')""",
                    目印 + "-" + 番号, "鍋 " + 目印 + "-" + 番号);
            jdbcTemplate.update("""
                    INSERT INTO "顧客別製品コード" ("取引先コード", "顧客側製品コード", "品目コード", "作成者", "更新者")
                    VALUES (?, ?, ?, 'test', 'test')""", 目印, "H" + 番号, 目印 + "-" + 番号);
        }
    }

    @Tag("US-08-AC3")
    @Test
    void 製品の対応を登録すると_同じファイルを取り込める() throws Exception {
        String 内容 = "H9,10,2026-01-05";
        assertThat(本文(確かめる(内容))).contains("製品の対応がないか").doesNotContain("取込を確定する");

        jdbcTemplate.update("""
                INSERT INTO "顧客別製品コード" ("取引先コード", "顧客側製品コード", "品目コード", "作成者", "更新者")
                VALUES (?, 'H9', ?, 'test', 'test')""", 目印, 目印 + "-1");

        assertThat(本文(確かめる(内容))).contains("読めた行 1 行", "取込を確定する");
    }

    @Tag("US-07-AC1")
    @Tag("US-07-AC2")
    @Tag("US-07-AC3")
    @Tag("US-07-AC4")
    @Test
    void 確かめてから確定すると_受注と履歴が残り_再送しても増えない() throws Exception {
        String 内容 = "H1,100,2026-01-05\nH2,50,2026-01-05";

        assertThat(本文(確かめる(内容))).contains("読めた行 2 行", "鍋 " + 目印 + "-1", "100 個", "取込を確定する");
        assertThat(件数()).isZero();

        String 要求 = UUID.randomUUID().toString();
        確定する(内容, 要求, false).andExpect(status().is3xxRedirection());
        確定する(内容, 要求, false).andExpect(status().is3xxRedirection());
        assertThat(取込の保管庫.取込がある(LocalDateTime.now().minusDays(2))).isTrue();
        assertThat(取込の保管庫.取込がある(LocalDateTime.now().plusDays(2))).isFalse();

        assertThat(件数()).isEqualTo(2);
        assertThat(jdbcTemplate.queryForList("""
                SELECT CONCAT_WS(' ', d."発注日", m."顧客側製品コード", CAST(m."受注数量" AS INTEGER), m."納期", m."ステータス")
                FROM "受注明細データ" m JOIN "受注データ" d ON d."受注番号" = m."受注番号"
                WHERE m."取引先コード" = ? ORDER BY m."受注行番号\"""", String.class, 目印))
                .containsExactly("2026-01-05 H1 100 2026-01-12 受注済", "2026-01-05 H2 50 2026-01-12 受注済");
        assertThat(画面()).contains("orders.csv", "2 行", "IM-", "sales");
        確定する("H3,1,2026-01-05", 要求, false).andExpect(status().isConflict());
    }

    @Tag("US-08-AC1")
    @Tag("US-08-AC2")
    @Test
    void 誤りが1行でもあれば_理由を示して_何も登録しない(CapturedOutput 出力) throws Exception {
        String 内容 = """
                H1,0,2026-01-05
                ZZ,1,2026-01-05
                H2,1,x
                H3,1,2026-01-05
                H3,2,2026-01-05
                H1,1,2099-01-01""";

        assertThat(本文(確かめる(内容))).contains("誤りが 5 行あります", "数量は、1〜999,999", "製品の対応がないか",
                "発注日を入力してください", "同じ製品コードの行があります", "今日までの日付").doesNotContain("取込を確定する");
        確定する(内容, UUID.randomUUID().toString(), false).andExpect(status().isUnprocessableContent());
        assertThat(出力).contains("event=IMPORT_FAILURE");
        assertThat(件数()).isZero();
    }

    @Tag("US-07-AC5")
    @Tag("US-08-AC4")
    @Test
    void 同じファイルは断り_同じ発注日の別のファイルは_新しい行だけを取り込む() throws Exception {
        String 一回目 = "H1,100,2026-01-05";
        確定する(一回目, UUID.randomUUID().toString(), false);

        assertThat(本文(確かめる(一回目))).contains("すでに取り込んでいます").doesNotContain("取込を確定する");
        確定する(一回目, UUID.randomUUID().toString(), false).andExpect(status().isConflict());

        String 二回目 = "H1,120,2026-01-05\nH2,30,2026-01-05";
        assertThat(本文(確かめる(二回目))).contains("まだ登録していない行は 1 行", "登録済みの数量と違います", "差分のみ取り込む");
        確定する(二回目, UUID.randomUUID().toString(), false).andExpect(status().isUnprocessableContent());
        確定する(二回目, UUID.randomUUID().toString(), true).andExpect(status().is3xxRedirection());
        assertThat(件数()).isEqualTo(2);
        確定する("H1,100,2026-01-05\nH2,30,2026-01-05\n", UUID.randomUUID().toString(), true)
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void 同じ発注日の別のファイルを同時に確定しても_受注は二重にならない() throws Exception {
        try (ExecutorService 並行 = Executors.newFixedThreadPool(2);
                ExecutorService ログインしたまま = new DelegatingSecurityContextExecutorService(並行,
                        TestSecurityContextHolder.getContext());
                Connection 先客 = ProductionDatabase.connectAsApp();
                PreparedStatement 文 = 先客.prepareStatement(
                        "SELECT 1 FROM \"顧客マスタ\" WHERE \"取引先コード\" = ? FOR UPDATE")) {
            先客.setAutoCommit(false);
            文.setString(1, 目印);
            文.execute();
            List<Future<Integer>> 作業 = Stream.of("H1,100,2026-01-05", "H1,100,2026-01-05\nH2,5,2026-01-05")
                    .map(内容 -> ログインしたまま.submit(() -> 確定する(内容, UUID.randomUUID().toString(), false)
                            .andReturn().getResponse().getStatus()))
                    .toList();
            await().untilAsserted(() -> assertThat(jdbcTemplate.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity
                    WHERE wait_event_type = 'Lock' AND datname = current_database()""", Integer.class)).isEqualTo(2));
            先客.rollback();

            assertThat(List.of(作業.getFirst().get(), 作業.getLast().get())).containsExactlyInAnyOrder(302, 422);
        }
        assertThat(jdbcTemplate.queryForList("""
                SELECT "顧客側製品コード" FROM "受注明細データ" WHERE "取引先コード" = ? AND "顧客側製品コード" = 'H1'""",
                String.class, 目印)).hasSize(1);
    }

    @Test
    void 取り消した行は_取込済みに数えず_取り込み直せる() throws Exception {
        確定する("H1,100,2026-01-05", UUID.randomUUID().toString(), false);
        jdbcTemplate.update("UPDATE \"受注明細データ\" SET \"ステータス\" = '取消', \"取消日時\" = now() WHERE \"取引先コード\" = ?", 目印);

        確定する("H1,80,2026-01-05", UUID.randomUUID().toString(), true).andExpect(status().is3xxRedirection());
        assertThat(件数()).isEqualTo(2);
    }

    @Test
    void ファイルを選ばなければ_そのことを伝える() throws Exception {
        mvc.perform(multipart("/imports/check").param("customer", 目印).param("requestId", "x").with(csrf()))
                .andExpect(status().isUnprocessableContent());
    }

    private int 件数() {
        return jdbcTemplate.queryForList("SELECT 1 FROM \"受注明細データ\" WHERE \"取引先コード\" = ?", 目印).size();
    }

    private ResultActions 確かめる(String 明細) throws Exception {
        return mvc.perform(multipart("/imports/check").file(ファイル(明細))
                .param("customer", 目印).param("requestId", UUID.randomUUID().toString()).with(csrf()));
    }

    private ResultActions 確定する(String 明細, String 要求, boolean 差分のみ) throws Exception {
        return mvc.perform(multipart("/imports").file(ファイル(明細)).param("customer", 目印)
                .param("requestId", 要求).param("diffOnly", String.valueOf(差分のみ)).with(csrf()));
    }

    private static MockMultipartFile ファイル(String 明細) {
        return new MockMultipartFile("file", "orders.csv", "text/csv",
                ("顧客側製品コード,数量,発注日\n" + 明細).getBytes(StandardCharsets.UTF_8));
    }

    private static String 本文(ResultActions 結果) throws Exception {
        return 結果.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String 画面() throws Exception {
        return mvc.perform(get("/imports").param("customer", 目印)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }
}
