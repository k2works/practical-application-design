package com.example.productionmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.顧客の用意;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

/** 月次依頼を、受注として登録する（US-06、S-02）。 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "営業")
class 受注の登録Test {

    private static final String 入力の画面 = "/orders/new";
    private static final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

    /** DB は共有なので、テストごとに別の顧客と製品を使う。 */
    private final String 目印 = UUID.randomUUID().toString().substring(0, 12);
    private final String 顧客 = "C-" + 目印;
    private final String 製品 = "P-" + 目印;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 顧客と製品を用意する() {
        顧客の用意.月次依頼の顧客(jdbcTemplate, 顧客, "顧客 " + 目印, "倉庫 " + 目印);
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, ?, '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""", 製品, "製品 " + 目印);
    }

    @Test
    void 月次依頼の顧客だけを選べる() throws Exception {
        String 週次 = "W-" + 目印;
        顧客の用意.週次発注の顧客(jdbcTemplate, 週次, "週次 " + 目印);

        mvc.perform(get(入力の画面))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("顧客 " + 目印)))
                .andExpect(content().string(not(containsString("週次 " + 目印))));
        顧客を選ぶ(週次).andExpect(content().string(containsString("顧客を選んでください")));
    }

    @Tag("US-06-AC1")
    @Test
    void 顧客を選ぶと_納期の決め方と既定の納品先が出る() throws Exception {
        顧客を選ぶ(顧客)
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("月次依頼"), containsString("納品指定日"), containsString("倉庫 " + 目印))));
    }

    @Tag("US-06-AC5")
    @Test
    void 登録すると受注番号が付き_明細が受注済になる() throws Exception {
        MvcResult 結果 = 登録する(製品, "100", 今日.toString()).andExpect(redirectedUrl(入力の画面)).andReturn();

        String 年月 = DateTimeFormatter.ofPattern("yyyyMM").format(今日);
        Map<String, Object> 受注 = jdbcTemplate.queryForMap("""
                SELECT j."受注番号", j."受注日" = ? AS "今日", CAST(j."発注方式" AS VARCHAR) AS "発注方式", j."作成者",
                       m."受注行番号", m."品目コード", CAST(m."受注数量" AS INTEGER) AS "受注数量", m."納期" = ? AS "指定日",
                       m."納品先番号", CAST(m."ステータス" AS VARCHAR) AS "ステータス", m."更新者"
                FROM "受注データ" j JOIN "受注明細データ" m ON m."受注番号" = j."受注番号"
                WHERE j."取引先コード" = ?""", 今日, 今日, 顧客);
        assertThat(受注)
                .containsEntry("今日", true).containsEntry("発注方式", "月次依頼").containsEntry("作成者", "admin")
                .containsEntry("受注行番号", 1).containsEntry("品目コード", 製品).containsEntry("受注数量", 100)
                .containsEntry("指定日", true).containsEntry("納品先番号", 1).containsEntry("ステータス", "受注済")
                .containsEntry("更新者", "admin");
        assertThat((String) 受注.get("受注番号")).matches("SO-" + 年月 + "-\\d{4,}");
        mvc.perform(get(入力の画面).flashAttrs(結果.getFlashMap()))
                .andExpect(content().string(allOf(
                        containsString(受注.get("受注番号") + " を登録しました"), containsString("製品 " + 目印),
                        containsString("100 個"), containsString("倉庫 " + 目印))));
    }

    @Tag("US-06-AC3")
    @ParameterizedTest
    @CsvSource({
        "なし, 100, 0,  製品を選んでください",
        "'',   100, 0,  製品を選んでください",
        "P-,   0,   0,  '数量は、1〜999,999 の整数で入力してください'",
        "P-,   100, -1, '納品指定日には、今日以降の日付を入力してください'"
    })
    void 誤りがあると登録されず_理由が出て入力が残る(String 選んだ製品, String 数量, int 今日からの日数, String 理由)
            throws Exception {
        String 日付 = 今日.plusDays(今日からの日数).toString();

        登録する(選んだ製品.replace("P-", 製品), 数量, 日付)
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(allOf(containsString("1 行目：" + 理由), containsString("倉庫 " + 目印),
                        containsString("value=\"" + 数量 + "\""), containsString("value=\"" + 日付 + "\""))));

        assertThat(jdbcTemplate.queryForList("SELECT 1 FROM \"受注データ\" WHERE \"取引先コード\" = ?", 顧客)).isEmpty();
    }

    @Tag("US-06-AC2")
    @Test
    void 複数の明細を_選んだ納品先で一度に登録できる() throws Exception {
        String 別の製品 = 製品を足す();
        顧客の用意.納品先を足す(jdbcTemplate, 顧客, 2, "第二倉庫 " + 目印);

        MvcResult 結果 = mvc.perform(post("/orders").with(csrf()).param("customer", 顧客).param("destination", "2")
                        .param("product", 製品, "", 別の製品).param("quantity", "100", "", "30")
                        .param("deliveryDate", 今日.toString(), "", 今日.plusDays(7).toString()))
                .andExpect(redirectedUrl(入力の画面)).andReturn();

        assertThat(明細()).containsExactly(
                Map.of("行", 1, "製品", 製品, "数量", 100, "納品先", 2), Map.of("行", 2, "製品", 別の製品, "数量", 30, "納品先", 2));
        mvc.perform(get(入力の画面).flashAttrs(結果.getFlashMap()))
                .andExpect(content().string(allOf(containsString("100 個"), containsString("30 個"),
                        containsString("第二倉庫 " + 目印))));
    }

    @Test
    void どの行の誤りかを示し_ほかの行の入力も残す() throws Exception {
        mvc.perform(post("/orders").with(csrf()).param("customer", 顧客).param("destination", "1")
                        .param("product", 製品, 製品).param("quantity", "100", "1,000")
                        .param("deliveryDate", 今日.toString(), 今日.plusDays(1).toString()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(allOf(containsString("2 行目：数量は、1〜999,999 の整数で入力してください"),
                        containsString("value=\"100\""), containsString("value=\"1,000\""))));

        assertThat(明細()).isEmpty();
    }

    @Test
    void 納品先を選ばないと登録できない() throws Exception {
        for (String 納品先 : new String[] {"", "9", "x"}) {
            mvc.perform(post("/orders").with(csrf()).param("customer", 顧客).param("destination", 納品先)
                            .param("product", 製品).param("quantity", "100").param("deliveryDate", 今日.toString()))
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(content().string(containsString("納品先を選んでください")));
        }
        assertThat(明細()).isEmpty();
    }

    @Test
    void 行を足すと_入力を残したまま次の行が出て_登録はされない() throws Exception {
        mvc.perform(post("/orders").with(csrf()).param("add", "").param("customer", 顧客).param("destination", "1")
                        .param("product", 製品).param("quantity", "123").param("deliveryDate", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("value=\"123\""),
                        containsString("2 行目の製品"), not(containsString("3 行目の製品")))));

        assertThat(明細()).isEmpty();
    }

    @Test
    void 五十行まで来ると_もう足せない() throws Exception {
        String[] 五十行 = Collections.nCopies(50, "1").toArray(String[]::new);

        mvc.perform(post("/orders").with(csrf()).param("add", "").param("customer", 顧客).param("quantity", 五十行))
                .andExpect(content().string(allOf(containsString("50 行目の製品"), not(containsString("51 行目の製品")),
                        not(containsString("name=\"add\"")))));
    }

    @Tag("US-06-AC4")
    @Test
    void 同じ製品と納品指定日の受注があると_確かめるまで登録しない() throws Exception {
        登録する(製品, "100", 今日.toString()).andExpect(redirectedUrl(入力の画面));
        String 先の明細 = 受注番号() + "-1";

        登録する(製品, "30", 今日.toString())
                .andExpect(status().isConflict())
                .andExpect(content().string(allOf(containsString("同じ顧客・製品・納品指定日の受注が、すでにあります"),
                        containsString(先の明細), containsString("100 個"), containsString("value=\"30\""),
                        containsString("重複を承知で登録する"), containsString("登録をやめる"))));
        assertThat(明細()).hasSize(1);

        確かめて登録する("30", "SO-000000-0000-1").andExpect(status().isConflict());
        assertThat(明細()).hasSize(1);

        確かめて登録する("30", 先の明細).andExpect(redirectedUrl(入力の画面));
        assertThat(明細()).hasSize(2);
    }

    @Tag("US-06-AC4")
    @Test
    void 納品指定日か顧客が違うか_取り消した受注なら_重複とみなさない() throws Exception {
        登録する(製品, "100", 今日.toString());

        登録する(製品, "100", 今日.plusDays(1).toString()).andExpect(redirectedUrl(入力の画面));
        jdbcTemplate.update("""
                UPDATE "受注明細データ" SET "ステータス" = '取消', "取消日時" = CURRENT_TIMESTAMP
                WHERE "取引先コード" = ?""", 顧客);
        登録する(製品, "100", 今日.toString()).andExpect(redirectedUrl(入力の画面));

        assertThat(明細()).hasSize(3);
    }

    @Test
    void 登録を二度押ししても_受注は一つだけできる() throws Exception {
        SecurityContext 利用者 = SecurityContextHolder.getContext();
        Callable<Integer> 登録 = () -> {
            SecurityContextHolder.setContext(利用者);
            return 登録する(製品, "100", 今日.toString()).andReturn().getResponse().getStatus();
        };
        try (ExecutorService 端末 = Executors.newFixedThreadPool(2)) {
            List<Integer> 応答 = new ArrayList<>();
            for (Future<Integer> 結果 : 端末.invokeAll(List.of(登録, 登録))) {
                応答.add(結果.get());
            }
            assertThat(応答).containsExactlyInAnyOrder(302, 409);
        }
        assertThat(明細()).hasSize(1);
    }

    @Test
    void 誤りがあっても_選んだ製品は残る() throws Exception {
        登録する(製品, "", "")
                .andExpect(content().string(matchesPattern(
                        "(?s).*value=\"" + 製品 + "\"\\s+selected=\"selected\".*")));
    }

    @Test
    void 項目が送られなくても_理由を出して断る() throws Exception {
        mvc.perform(post("/orders").with(csrf()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("顧客を選んでください")));
    }

    @Tag("US-22-AC4")
    @Test
    @WithAnonymousUser
    void 未ログインでは開くことも登録することもできない() throws Exception {
        mvc.perform(get(入力の画面)).andExpect(redirectedUrl("/login"));
        登録する(製品, "100", 今日.toString()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void ホームから受注登録へ移れる() throws Exception {
        mvc.perform(get("/")).andExpect(content().string(containsString("href=\"" + 入力の画面 + "\"")));
    }

    private ResultActions 確かめて登録する(String 数量, String 確かめた明細) throws Exception {
        return mvc.perform(post("/orders").with(csrf()).param("customer", 顧客).param("destination", "1")
                .param("product", 製品).param("quantity", 数量).param("deliveryDate", 今日.toString())
                .param("acknowledged", 確かめた明細).param("confirm", ""));
    }

    private String 製品を足す() {
        String コード = "Q-" + 目印;
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, ?, '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""", コード, "別の製品 " + 目印);
        return コード;
    }

    private String 受注番号() {
        return jdbcTemplate.queryForObject("SELECT \"受注番号\" FROM \"受注データ\" WHERE \"取引先コード\" = ?",
                String.class, 顧客);
    }

    private List<Map<String, Object>> 明細() {
        return jdbcTemplate.queryForList("""
                SELECT "受注行番号" AS "行", "品目コード" AS "製品", CAST("受注数量" AS INTEGER) AS "数量", "納品先番号" AS "納品先"
                FROM "受注明細データ" WHERE "取引先コード" = ? ORDER BY "受注番号", "受注行番号"
                """, 顧客);
    }

    private ResultActions 顧客を選ぶ(String コード) throws Exception {
        return mvc.perform(get(入力の画面).param("customer", コード));
    }

    private ResultActions 登録する(String 選んだ製品, String 数量, String 日付) throws Exception {
        return mvc.perform(post("/orders").with(csrf())
                .param("customer", 顧客)
                .param("destination", "1")
                .param("product", 選んだ製品)
                .param("quantity", 数量)
                .param("deliveryDate", 日付));
    }
}
