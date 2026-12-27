package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.example.productionmanagement.database.ProductionDatabase;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** 共用端末のログインは、無操作でも終業まで切れず、終業の時刻に切れる（US-36、NFR-S-05）。 */
@SpringBootTest
@AutoConfigureMockMvc
class 共用端末の期限Test {

    private static final String 共用 = "press-shared";
    private static final String 個人 = "office-person";
    private static final String PASSWORD = "correct-horse-battery";
    private static final ZoneId 日本 = ZoneId.of("Asia/Tokyo");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder encoder;

    @MockitoBean
    private Clock 時計;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 共用と個人の利用者を用意する() {
        登録する(共用, true);
        登録する(個人, false);
        when(時計.getZone()).thenReturn(日本);
    }

    @Test
    void 共用端末は終業まで無操作でも切れない() throws Exception {
        MockHttpSession 端末 = ログインする(共用, 時刻(8, 30));

        assertThat(端末.getMaxInactiveInterval()).isEqualTo((int) Duration.ofHours(12).toSeconds());
        ログインが続いている(端末, 時刻(20, 29));
    }

    @Tag("US-36-AC3")
    @Test
    void 共用端末は使っている途中でも_終業の時刻に切れる() throws Exception {
        MockHttpSession 端末 = ログインする(共用, 時刻(8, 30));
        ログインが続いている(端末, 時刻(20, 29));

        時刻にする(時刻(20, 30));
        mvc.perform(get("/").session(端末)).andExpect(redirectedUrl("/login"));

        assertThat(端末.isInvalid()).isTrue();
    }

    @Test
    void 終業の後の共用端末と_個人の利用者は_無操作三十分で切れる() throws Exception {
        MockHttpSession 残業 = ログインする(共用, 時刻(21, 0));
        MockHttpSession 事務 = ログインする(個人, 時刻(8, 30));

        assertThat(残業.getMaxInactiveInterval()).isNotEqualTo((int) Duration.ofHours(12).toSeconds());
        assertThat(事務.getMaxInactiveInterval()).isEqualTo(残業.getMaxInactiveInterval());
        ログインが続いている(残業, 時刻(21, 10));
        ログインが続いている(事務, 時刻(20, 40));
    }

    private MockHttpSession ログインする(String 利用者, LocalDateTime 日時) throws Exception {
        時刻にする(日時);
        return (MockHttpSession) mvc.perform(formLogin().user(利用者).password(PASSWORD))
                .andExpect(authenticated().withUsername(利用者))
                .andReturn().getRequest().getSession();
    }

    private void ログインが続いている(MockHttpSession 端末, LocalDateTime 日時) throws Exception {
        時刻にする(日時);
        mvc.perform(get("/").session(端末)).andExpect(authenticated());
    }

    private void 時刻にする(LocalDateTime 日時) {
        when(時計.instant()).thenReturn(日時.atZone(日本).toInstant());
    }

    private static LocalDateTime 時刻(int 時, int 分) {
        return LocalDateTime.of(2027, 1, 5, 時, 分);
    }

    private void 登録する(String 利用者, boolean 共用端末) {
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "仮パスワード",
                    "共用端末", "作成者", "更新者")
                VALUES (?, '期限の確認', '200', ?, FALSE, ?, 'test', 'test')
                ON CONFLICT ("ログインID") DO NOTHING""", 利用者, encoder.encode(PASSWORD), 共用端末);
    }
}
