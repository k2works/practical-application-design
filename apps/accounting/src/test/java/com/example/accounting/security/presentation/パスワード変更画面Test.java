package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.記録の初期化;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;

/** 本人のパスワードの変更（IT3 の決定 4）。 */
@SpringBootTest(properties = "accounting.initial-passwords-random=false")
@ActiveProfiles("dev")
class パスワード変更画面Test {

    private static final String 今の値 = UUID.randomUUID().toString();
    private static final String 新しい値 = "新しい合言葉-" + UUID.randomUUID();

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;
    private String 元のハッシュ;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> 今の値);
    }

    @BeforeEach
    void 用意する() {
        mvc = 画面の呼び出し.用意する(context);
        元のハッシュ = ハッシュ();
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = ? WHERE \"ログインID\" = 'keiri'", 元のハッシュ);
    }

    @Test
    void 変えると_新しいパスワードだけでログインでき_ほかのログインは切れる() throws Exception {
        MockHttpSession 変える端末 = ログインする(今の値);
        MockHttpSession ほかの端末 = ログインする(今の値);

        assertThat(変える(変える端末, 今の値, 新しい値, 新しい値).getResponse().getRedirectedUrl())
                .isEqualTo("/password/change?done=true");

        assertThat(開く(変える端末, "/password/change?done=true")).contains("パスワードを変更しました。");
        mvc.perform(get("/journals/new").session(ほかの端末)).andExpect(redirectedUrl("/login?expired"));
        mvc.perform(formLogin().user("keiri").password(今の値)).andExpect(unauthenticated());
        mvc.perform(formLogin().user("keiri").password(新しい値)).andExpect(authenticated());
        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains("keiri/変更/成功/利用者マスタ/keiri");
    }

    @Test
    void 確認の違いと規則の違反と今と同じ値は_理由を示して断る() throws Exception {
        MockHttpSession 端末 = ログインする(今の値);

        assertThat(理由(端末, 今の値, 新しい値, 新しい値 + "x")).contains("確認の入力が一致しません");
        assertThat(理由(端末, 今の値, "short", "short")).contains("パスワードは 8 文字以上にしてください");
        assertThat(理由(端末, 今の値, 今の値, 今の値)).contains("今と同じパスワードは使えません");
        assertThat(ハッシュ()).isEqualTo(元のハッシュ);
    }

    @Test
    void 今のパスワードの誤りは失敗に数え_続けばロックする() throws Exception {
        MockHttpSession 端末 = ログインする(今の値);
        for (int 回 = 0; 回 < 5; 回++) {
            assertThat(理由(端末, 今の値 + "x", 新しい値, 新しい値)).contains("今のパスワードが違います");
        }

        assertThat(理由(端末, 今の値, 新しい値, 新しい値)).contains("続けて失敗したため");
        assertThat(ハッシュ()).isEqualTo(元のハッシュ);
        mvc.perform(formLogin().user("keiri").password(今の値)).andExpect(unauthenticated());
    }

    private MockHttpSession ログインする(String 値) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user("keiri").password(値))
                .andExpect(authenticated()).andReturn().getRequest().getSession(false);
    }

    private MvcResult 変える(MockHttpSession 端末, String 今, String 新しい, String 確認) throws Exception {
        return mvc.perform(post("/password/change").session(端末).with(csrf())
                .param("current", 今).param("password", 新しい).param("confirmation", 確認)).andReturn();
    }

    private String 理由(MockHttpSession 端末, String 今, String 新しい, String 確認) throws Exception {
        MvcResult 結果 = 変える(端末, 今, 新しい, 確認);
        assertThat(結果.getResponse().getStatus()).isEqualTo(422);
        return 結果.getResponse().getContentAsString();
    }

    private String 開く(MockHttpSession 端末, String 住所) throws Exception {
        return mvc.perform(get(住所).session(端末)).andReturn().getResponse().getContentAsString();
    }

    private String ハッシュ() {
        return jdbcTemplate.queryForObject(
                "SELECT \"パスワードハッシュ\" FROM \"利用者マスタ\" WHERE \"ログインID\" = 'keiri'", String.class);
    }
}
