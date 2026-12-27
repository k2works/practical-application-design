package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** 管理者が利用者を登録し、役割を割り当て、止める（US-37、S-16）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class 利用者の管理Test {

    private static final String 一覧 = "/users";
    private static final String 誤り = "wrong-password";

    /** DB は共有なので、テストごとに別の利用者を使う。 */
    private final String 対象 = "u-" + UUID.randomUUID();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    /** DB は共有なので、止めた利用者を戻す。 */
    @AfterEach
    void 止めた利用者を戻す() {
        jdbcTemplate.update("""
                UPDATE "利用者マスタ" SET "利用者状態" = '有効', "停止日時" = NULL WHERE "利用者状態" = '停止'""");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/users", "/users/new", "/users/admin/edit"})
    void 管理者でなければ画面を開けない(String 画面) throws Exception {
        mvc.perform(get(画面).with(user("sato").roles("生産管理課"))).andExpect(status().isForbidden());
        mvc.perform(get(画面).with(管理者())).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/admin", "/admin/stop", "/admin/resume", "/admin/unlock", "/admin/password-reset"})
    void 管理者でなければ送れない(String 操作) throws Exception {
        mvc.perform(post(一覧 + 操作).with(user("sato").roles("生産管理課")).with(csrf())).andExpect(status().isForbidden());
    }

    @Tag("US-37-AC1")
    @Test
    void ホームの入口は_管理者にだけ出す() throws Exception {
        mvc.perform(get("/").with(管理者())).andExpect(content().string(containsString("href=\"/users\"")));
        mvc.perform(get("/").with(user("admin").roles("営業")))
                .andExpect(content().string(not(containsString("href=\"/users\""))));
    }

    @Test
    void 登録した利用者は_渡されたパスワードでログインし_自分のパスワードを決める(CapturedOutput 出力) throws Exception {
        String 渡す値 = 登録する("営業", "社長");

        mvc.perform(get(一覧).with(管理者()))
                .andExpect(content().string(containsString(対象)))
                .andExpect(content().string(containsString("営業、社長")))
                .andExpect(content().string(not(containsString(渡す値))));
        mvc.perform(formLogin().user(対象).password(渡す値)).andExpect(authenticated().withUsername(対象));
        assertThat(読む("SELECT \"仮パスワード\" FROM \"利用者マスタ\" WHERE \"ログインID\" = ?")).isEqualTo("t");
        assertThat(監査("登録")).isEqualTo("admin 成功 役割：営業、社長");
        assertThat(出力.getAll()).doesNotContain(渡す値);
        assertThat(jdbcTemplate.queryForObject("""
                SELECT count(*) FROM "変更履歴データ"
                WHERE concat("変更前データ", "変更後データ") LIKE '%' || ? || '%'""", Integer.class, 渡す値)).isZero();
    }

    @Tag("US-37-AC1")
    @Test
    void 渡すパスワードは_一度だけ画面に出す() throws Exception {
        MockHttpSession 端末 = new MockHttpSession();
        mvc.perform(登録の要求(対象, "営業").session(端末)).andExpect(redirectedUrl(一覧));

        mvc.perform(get(一覧).session(端末).with(管理者())).andExpect(content().string(containsString("最初のパスワード")));
        mvc.perform(get(一覧).session(端末).with(管理者()))
                .andExpect(content().string(not(containsString("最初のパスワード"))));
    }

    @ParameterizedTest
    @CsvSource({
        "'', 200, sato, 営業, 氏名を入力してください",
        "佐藤, 999, sato, 営業, 所属を選んでください",
        "佐藤, 200, Sato, 営業, ログイン ID は、英小文字",
        "佐藤, 200, sato, 部長, 役割を選んでください"
    })
    void 入力に誤りがあれば_理由を示して登録しない(String 氏名, String 部門, String ID, String 役割, String 理由) throws Exception {
        mvc.perform(post(一覧).with(管理者()).with(csrf()).param("name", 氏名).param("department", 部門)
                        .param("loginId", ID).param("roles", 役割))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString(理由)));
    }

    @Test
    void 役割を選ばなければ_理由を示して登録しない() throws Exception {
        mvc.perform(post(一覧).with(管理者()).with(csrf())
                        .param("name", "佐藤").param("department", "200").param("loginId", 対象))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("役割を 1 つ以上選んでください")));
    }

    @Test
    void 欄が送られなくても_理由を示す() throws Exception {
        mvc.perform(post(一覧).with(管理者()).with(csrf()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("氏名を入力してください")));
    }

    @Test
    void 同じログインIDは登録できない() throws Exception {
        登録する("営業");

        mvc.perform(登録の要求(対象, "社長"))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("すでに使われています")));
        assertThat(役割()).isEqualTo("営業");
    }

    @Tag("US-37-AC3")
    @Test
    void 共用端末の利用者を登録できる() throws Exception {
        mvc.perform(登録の要求(対象, "製造課").param("shared", "true")).andExpect(redirectedUrl(一覧));

        assertThat(読む("SELECT \"共用端末\" FROM \"利用者マスタ\" WHERE \"ログインID\" = ?")).isEqualTo("t");
        変更する(1, "営業").andExpect(status().isUnprocessableContent());
    }

    @Test
    void 氏名と所属と役割を変えられ_誰が何から何へ変えたかが残る() throws Exception {
        登録する("営業", "社長");

        変更する(1, "営業", "品質管理課").andExpect(redirectedUrl(一覧));

        mvc.perform(get("/users/{id}/edit", 対象).with(管理者()))
                .andExpect(content().string(containsString("佐藤 改")));
        assertThat(役割()).isEqualTo("営業、品質管理課");
        assertThat(監査("権限変更")).isEqualTo("admin 成功 役割：営業、社長 から 営業、品質管理課 へ");
        assertThat(読む("""
                SELECT string_agg(concat_ws(' ', h."操作種別", h."変更者",
                           coalesce(h."変更前データ", h."変更後データ") ->> '役割'), '、' ORDER BY h."ID")
                FROM "変更履歴データ" h JOIN "利用者マスタ" u ON h."レコードID" LIKE u."利用者ID" || '/%'
                WHERE h."テーブル名" = '利用者役割' AND u."ログインID" = ?"""))
                .contains("INSERT admin 営業", "INSERT admin 社長", "DELETE admin 社長", "INSERT admin 品質管理課");
    }

    @Test
    void 役割が同じなら_権限の変更として残さず_ログインも切らない() throws Exception {
        MockHttpSession 端末 = ログインする(登録する("営業"));

        変更する(1, "営業").andExpect(redirectedUrl(一覧));

        assertThat(監査("権限変更")).isNull();
        使える(端末);
    }

    @Test
    void ほかの人が先に変えていれば断り_最新の内容を示す() throws Exception {
        登録する("営業");
        変更する(1, "営業").andExpect(redirectedUrl(一覧));

        変更する(1, "社長")
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("ほかの人が先に変えました")))
                .andExpect(content().string(containsString("name=\"version\" value=\"2\"")));
        assertThat(役割()).isEqualTo("営業");
    }

    @Tag("US-37-AC2")
    @Test
    void ログインの失敗は_変更の衝突にしない() throws Exception {
        登録する("営業");
        mvc.perform(formLogin().user(対象).password(誤り)).andExpect(unauthenticated());

        変更する(1, "社長").andExpect(redirectedUrl(一覧));
    }

    @Test
    void 停止すると_ログイン中の端末も使えなくなり_再開できる() throws Exception {
        String 渡した値 = 登録する("営業");
        MockHttpSession 端末 = ログインする(渡した値);

        操作する("stop").andExpect(redirectedUrl(一覧));

        使えない(端末);
        mvc.perform(formLogin().user(対象).password(渡した値)).andExpect(unauthenticated());
        assertThat(読む("SELECT \"停止日時\" IS NOT NULL FROM \"利用者マスタ\" WHERE \"ログインID\" = ?")).isEqualTo("t");
        assertThat(監査("更新")).isEqualTo("admin 成功 停止");

        操作する("resume").andExpect(redirectedUrl(一覧));
        mvc.perform(formLogin().user(対象).password(渡した値)).andExpect(authenticated());
        assertThat(監査("更新")).isEqualTo("admin 成功 再開");
    }

    @Tag("US-37-AC2")
    @Test
    void 役割を変えると_ほかの端末のログインを切る() throws Exception {
        MockHttpSession 端末 = ログインする(登録する("営業"));

        変更する(1, "社長").andExpect(redirectedUrl(一覧));

        使えない(端末);
    }

    @Test
    void 最後の管理者は_止めることも役割を外すこともできない() throws Exception {
        登録する("管理者");
        ほかの利用者を止める(対象);

        操作する("stop").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("管理者がいなくなる")));
        変更する(1, "営業").andExpect(status().isUnprocessableContent());

        assertThat(役割()).isEqualTo("管理者");
    }

    /** 2 人の管理者が互いを同時に止めても、1 人は残る。 */
    @Test
    void 同時に止めても_管理者は残る() throws Exception {
        String もう一人 = 対象 + "-b";
        登録する("管理者");
        mvc.perform(登録の要求(もう一人, "管理者")).andExpect(redirectedUrl(一覧));
        ほかの利用者を止める(もう一人);
        List<Callable<Integer>> 停止 = List.of(() -> 止めた結果(対象), () -> 止めた結果(もう一人));

        try (ExecutorService 並行 = Executors.newFixedThreadPool(2)) {
            assertThat(並行.invokeAll(停止).stream().map(Future::resultNow)).containsExactlyInAnyOrder(302, 422);
        }
    }

    @Test
    void ロックを解くと_すぐにログインできる() throws Exception {
        String 渡した値 = 登録する("営業");
        ロックさせる();
        mvc.perform(get("/users/{id}/edit", 対象).with(管理者())).andExpect(content().string(containsString("ロックを解く")));

        操作する("unlock").andExpect(redirectedUrl(一覧));

        mvc.perform(formLogin().user(対象).password(渡した値)).andExpect(authenticated());
        mvc.perform(get("/users/{id}/edit", 対象).with(管理者()))
                .andExpect(content().string(not(containsString("ロックを解く"))));
        assertThat(監査("更新")).isEqualTo("admin 成功 ロックの解除");
    }

    @Test
    void パスワードを渡し直すと_前の値とほかの端末が使えなくなり_ロックも解ける() throws Exception {
        String 前の値 = 登録する("営業");
        MockHttpSession 端末 = ログインする(前の値);
        ロックさせる();

        String 新しい値 = 渡されたパスワード(操作する("password-reset"));

        使えない(端末);
        assertThat(新しい値).isNotEqualTo(前の値);
        mvc.perform(formLogin().user(対象).password(前の値)).andExpect(unauthenticated());
        mvc.perform(formLogin().user(対象).password(新しい値)).andExpect(authenticated());
        assertThat(監査("更新")).isEqualTo("admin 成功 パスワードの再設定");
    }

    @Test
    void 本人がパスワードを変えると_ほかの端末のログインを切る() throws Exception {
        String 渡した値 = 登録する("営業");
        MockHttpSession 手元 = ログインする(渡した値);
        MockHttpSession ほか = ログインする(渡した値);

        mvc.perform(post("/password").session(手元).with(csrf()).param("current", 渡した値)
                .param("next", "my-own-long-secret").param("confirm", "my-own-long-secret"))
                .andExpect(redirectedUrl("/login?changed"));

        使えない(ほか);
    }

    @Tag("US-38-AC1")
    @Tag("US-38-AC2")
    @ParameterizedTest
    @ValueSource(strings = {"nobody-here", "NOT-VALID"})
    void いない利用者は_404(String ID) throws Exception {
        mvc.perform(get("/users/{id}/edit", ID).with(管理者())).andExpect(status().isNotFound());
        mvc.perform(post("/users/{id}/stop", ID).with(管理者()).with(csrf())).andExpect(status().isNotFound());
    }

    private String 登録する(String... 役割) throws Exception {
        return 渡されたパスワード(mvc.perform(登録の要求(対象, 役割)));
    }

    private static String 渡されたパスワード(ResultActions 結果) throws Exception {
        Object 値 = 結果.andExpect(redirectedUrl(一覧)).andReturn().getFlashMap().get("password");
        assertThat(値).asString().matches("[a-z2-9]{4}(-[a-z2-9]{4}){2}");
        return 値.toString();
    }

    private static MockHttpServletRequestBuilder 登録の要求(String ID, String... 役割) {
        return post(一覧).with(管理者()).with(csrf())
                .param("name", "佐藤").param("department", "200").param("loginId", ID).param("roles", 役割);
    }

    private ResultActions 変更する(int 版, String... 役割) throws Exception {
        return mvc.perform(post("/users/{id}", 対象).with(管理者()).with(csrf())
                .param("name", "佐藤 改").param("department", "210").param("roles", 役割)
                .param("version", String.valueOf(版)));
    }

    private ResultActions 操作する(String 操作) throws Exception {
        return mvc.perform(post("/users/{id}/{action}", 対象, 操作).with(管理者()).with(csrf()));
    }

    private int 止めた結果(String ID) throws Exception {
        return mvc.perform(post("/users/{id}/stop", ID).with(管理者()).with(csrf())).andReturn().getResponse().getStatus();
    }

    private void ロックさせる() throws Exception {
        for (int 回 = 0; 回 < 5; 回++) {
            mvc.perform(formLogin().user(対象).password(誤り)).andExpect(unauthenticated());
        }
    }

    private MockHttpSession ログインする(String パスワード) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user(対象).password(パスワード))
                .andExpect(authenticated()).andReturn().getRequest().getSession();
    }

    /** 仮のパスワードの間も開ける画面で確かめる。 */
    private void 使える(MockHttpSession 端末) throws Exception {
        mvc.perform(get("/password").session(端末)).andExpect(status().isOk());
    }

    private void 使えない(MockHttpSession 端末) throws Exception {
        mvc.perform(get("/password").session(端末)).andExpect(redirectedUrl("/login"));
        assertThat(端末.isInvalid()).isTrue();
    }

    /** 対象の利用者と、渡した利用者だけを有効なまま残す。 */
    private void ほかの利用者を止める(String 残す利用者) {
        jdbcTemplate.update("""
                UPDATE "利用者マスタ" SET "利用者状態" = '停止', "停止日時" = CURRENT_TIMESTAMP
                WHERE "利用者状態" = '有効' AND "ログインID" NOT IN (?, ?)""", 対象, 残す利用者);
    }

    private String 役割() {
        return 読む("""
                SELECT string_agg(CAST(r."役割" AS VARCHAR), '、' ORDER BY r."役割")
                FROM "利用者役割" r JOIN "利用者マスタ" u ON u."利用者ID" = r."利用者ID" WHERE u."ログインID" = ?""");
    }

    /** その操作の、最後の記録。なければ null。 */
    private String 監査(String 操作) {
        return jdbcTemplate.queryForList("""
                SELECT concat_ws(' ', "ログインID", "結果", "備考") FROM "監査ログデータ"
                WHERE "テーブル名" = '利用者マスタ' AND "レコードID" = ? AND "操作" = CAST(? AS "監査操作")
                ORDER BY "ID" DESC""", String.class, 対象, 操作).stream().findFirst().orElse(null);
    }

    private String 読む(String sql) {
        return jdbcTemplate.queryForObject(sql, String.class, 対象);
    }

    private static RequestPostProcessor 管理者() {
        return user("admin").roles("管理者");
    }
}
