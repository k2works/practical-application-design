package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * 専務が利用者を管理する（US-23）。最後の管理者を確かめるため、ほかのテストと DB を分ける。
 */
@SpringBootTest(properties = "sales.test.database=user-management")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 利用者管理画面Test {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 登録すると社員と利用者ができ初期パスワードを1回だけ表示する() throws Exception {
        MvcResult 登録 = mvc.perform(登録する("hanako", "佐藤 花子", "店舗スタッフ", "経理"))
                .andExpect(redirectedUrl("/users/registered"))
                .andReturn();
        String 初期パスワード = (String) 登録.getFlashMap().get("initialPassword");

        assertThat(初期パスワード).hasSizeGreaterThanOrEqualTo(16);
        assertThat(本文(get("/users/registered").flashAttrs(登録.getFlashMap()))).contains("hanako", 初期パスワード);
        assertThat(本文(get("/users"))).contains("佐藤 花子", "直営小売店課", "店舗スタッフ", "経理").doesNotContain(初期パスワード);
        mvc.perform(get("/users/registered").with(user("senmu"))).andExpect(redirectedUrl("/users"));
        mvc.perform(formLogin().user("hanako").password(初期パスワード)).andExpect(redirectedUrl("/"));
        mvc.perform(get("/").with(user("hanako"))).andExpect(redirectedUrl("/password"));
        assertThat(jdbc.queryForObject("SELECT e.\"社員コード\" FROM \"社員マスタ\" e JOIN \"利用者マスタ\" u"
                + " ON u.\"社員コード\" = e.\"社員コード\" WHERE u.\"ログインID\" = 'hanako'", String.class))
                .startsWith("EMP-");
        assertThat(監査("hanako")).contains("登録 役割: 店舗スタッフ、経理");
    }

    @Test
    void 使われているログインIDは理由を示して拒否する() throws Exception {
        assertThat(本文(登録する("staff", "別の人", "経理"))).contains("このログイン ID は使われています", "別の人");
    }

    @Test
    void 役割を変えると次の要求から効き監査ログに残る() throws Exception {
        mvc.perform(登録する("jiro", "鈴木 次郎", "経理")).andExpect(redirectedUrl("/users/registered"));
        jdbc.update("UPDATE \"利用者マスタ\" SET \"初回設定済\" = TRUE WHERE \"ログインID\" = 'jiro'");
        mvc.perform(get("/retail-sales").with(user("jiro"))).andExpect(status().isForbidden());

        mvc.perform(変更する("jiro", "鈴木 二郎", "店舗スタッフ")).andExpect(redirectedUrl("/users"));

        mvc.perform(get("/retail-sales").with(user("jiro"))).andExpect(status().isOk());
        assertThat(本文(get("/users/jiro"))).contains("鈴木 二郎");
        assertThat(監査("jiro")).contains("権限変更 役割: 経理 → 店舗スタッフ", "更新 氏名・所属の変更");
    }

    @Test
    void 停止した利用者はログインできず記録は残る() throws Exception {
        String 初期パスワード = (String) mvc.perform(登録する("saburo", "田中 三郎", "店舗スタッフ"))
                .andReturn().getFlashMap().get("initialPassword");
        jdbc.update("UPDATE \"利用者マスタ\" SET \"初回設定済\" = TRUE WHERE \"ログインID\" = 'saburo'");
        mvc.perform(formLogin().user("saburo").password(初期パスワード)).andExpect(redirectedUrl("/"));
        mvc.perform(get("/retail-sales").with(user("saburo"))).andExpect(status().isOk());
        String パスワードの前の記録 = 監査("saburo").toString();

        mvc.perform(post("/users/saburo/stop").with(user("senmu")).with(csrf())).andExpect(redirectedUrl("/users"));

        mvc.perform(formLogin().user("saburo").password(初期パスワード)).andExpect(unauthenticated());
        mvc.perform(get("/retail-sales").with(user("saburo"))).andExpect(status().isForbidden());
        assertThat(本文(get("/users"))).contains("停止");
        assertThat(監査("saburo").toString()).contains("更新 停止", パスワードの前の記録.substring(1, 3));
    }

    @Test
    void ただ1人の管理者は役割を外すことも停止もできない() throws Exception {
        assertThat(本文(変更する("senmu", "専務", "経営"))).contains("管理者がいなくなる");
        mvc.perform(post("/users/senmu/stop").with(user("senmu")).with(csrf())).andExpect(status().isOk());

        assertThat(jdbc.queryForList("SELECT CAST(r.\"役割\" AS VARCHAR) FROM \"利用者役割\" r JOIN \"利用者マスタ\" u"
                + " ON u.\"利用者ID\" = r.\"利用者ID\" WHERE u.\"ログインID\" = 'senmu'"
                + " AND u.\"利用者状態\" = '有効'", String.class)).contains("管理者");
    }

    @Test
    void ロックされた利用者を表示し解除するとログインできる() throws Exception {
        MvcResult 登録 = mvc.perform(登録する("shiro", "高橋 四郎", "店舗スタッフ")).andReturn();
        String 初期パスワード = (String) 登録.getFlashMap().get("initialPassword");
        for (int i = 0; i < 5; i++) {
            mvc.perform(formLogin().user("shiro").password("wrong-" + i));
        }
        assertThat(本文(get("/users/shiro"))).contains("ロック中", "/users/shiro/unlock");

        mvc.perform(post("/users/shiro/unlock").with(user("senmu")).with(csrf())).andExpect(redirectedUrl("/users"));

        mvc.perform(formLogin().user("shiro").password(初期パスワード)).andExpect(redirectedUrl("/"));
        assertThat(本文(get("/users/shiro"))).doesNotContain("ロック中");
        assertThat(監査("shiro")).contains("更新 ロックの解除");
    }

    @Test
    void 役割に許す操作を変えると次の要求から効き監査ログに残る() throws Exception {
        mvc.perform(登録する("goro", "伊藤 五郎", "工場")).andExpect(redirectedUrl("/users/registered"));
        jdbc.update("UPDATE \"利用者マスタ\" SET \"初回設定済\" = TRUE WHERE \"ログインID\" = 'goro'");
        mvc.perform(get("/proposals").with(user("goro"))).andExpect(status().isForbidden());

        mvc.perform(許す操作を変える("工場", "提案", "案内")).andExpect(redirectedUrl("/permissions?saved"));

        mvc.perform(get("/proposals").with(user("goro"))).andExpect(status().isOk());
        assertThat(監査("工場")).contains("権限変更 工場: 入荷の記録、引当と出庫、補充入庫、棚卸、在庫照会、期限の通知、試作の記録 → 提案、案内");
    }

    @Test
    void 管理者の操作は理由を示して変更を拒否する() throws Exception {
        assertThat(本文(許す操作を変える("管理者", "提案"))).contains("管理者の操作は変えられません");
        mvc.perform(get("/users").with(user("senmu"))).andExpect(status().isOk());
    }

    @ParameterizedTest
    @CsvSource({"経営,利用者の管理", "店舗スタッフ,利用者の管理", "店舗スタッフ,商品の管理", "店舗スタッフ,監査ログの参照",
        "店舗スタッフ,前日以前の販売の取消", "店舗スタッフ,七日より前の後入力"})
    void 要件で使わせない操作は役割に許せない(String 役割名, String 操作名) throws Exception {
        assertThat(本文(許す操作を変える(役割名, 操作名))).contains("この役割には許せません");
        assertThat(監査(役割名)).noneMatch(行 -> 行.contains(操作名));
    }

    @Test
    void ない所属と役割は理由を示して拒否する() throws Exception {
        assertThat(本文(post("/users").param("loginId", "rokuro").param("name", "六郎")
                .param("department", "999999").param("roles", "経理"))).contains("所属を選んでください");
        assertThat(本文(登録する("rokuro", "六郎", "社長"))).contains("役割を選んでください");
        assertThat(本文(許す操作を変える("社長", "提案"))).contains("役割を選んでください");
    }

    private MockHttpServletRequestBuilder 許す操作を変える(String 役割名, String... 操作一覧) {
        return post("/permissions").with(user("senmu")).with(csrf())
                .param("role", 役割名)
                .param("operations", 操作一覧);
    }

    private MockHttpServletRequestBuilder 登録する(String ログインID, String 氏名, String... 役割一覧) {
        return post("/users").with(user("senmu")).with(csrf())
                .param("loginId", ログインID)
                .param("name", 氏名)
                .param("department", "121000")
                .param("roles", 役割一覧);
    }

    private MockHttpServletRequestBuilder 変更する(String ログインID, String 氏名, String... 役割一覧) {
        return post("/users/" + ログインID).with(user("senmu")).with(csrf())
                .param("name", 氏名)
                .param("department", "121000")
                .param("roles", 役割一覧);
    }

    private String 本文(MockHttpServletRequestBuilder 要求) throws Exception {
        return Objects.requireNonNull(mvc.perform(要求.with(user("senmu")).with(csrf()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private List<String> 監査(String レコードID) {
        return jdbc.queryForList("SELECT CAST(\"操作\" AS VARCHAR) || ' ' || COALESCE(\"備考\", '')"
                + " FROM \"監査ログデータ\" WHERE \"ログインID\" = 'senmu' AND \"レコードID\" = ? ORDER BY \"ID\"",
                String.class, レコードID);
    }
}
