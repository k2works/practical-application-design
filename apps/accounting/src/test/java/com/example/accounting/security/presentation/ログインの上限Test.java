package com.example.accounting.security.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import com.example.accounting.testsupport.進められる時計;
import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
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
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

/** 操作を続けていても、ログインから 12 時間で切れる（NFR-S-05）。 */
@SpringBootTest
@ActiveProfiles("dev")
class ログインの上限Test {

    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final 進められる時計 時計 = new 進められる時計(Clock.system(ZoneId.of("Asia/Tokyo")));
    private static final Duration 切れる直前 = Duration.ofHours(12).minusMinutes(1);

    @TestBean(methodName = "時計を渡す")
    private Clock clock;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;
    private MockHttpSession セッション;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
    }

    static Clock 時計を渡す() {
        return 時計;
    }

    @BeforeEach
    void ログインする() throws Exception {
        mvc = 画面の呼び出し.用意する(context);
        セッション = (MockHttpSession) mvc.perform(formLogin().user("keiri").password(PASSWORD))
                .andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
    }

    @AfterEach
    void 時計と記録を戻す() {
        時計.戻す();
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 十二時間が過ぎると_画面はログインへ移る() throws Exception {
        時計.進める(切れる直前);
        mvc.perform(get("/journals/new").session(セッション)).andExpect(status().isOk());

        時計.進める(Duration.ofMinutes(1));
        mvc.perform(get("/journals/new").session(セッション)).andExpect(redirectedUrl("/login"));
    }

    @Test
    void 切れた後のAPIは_移さずに401を返す() throws Exception {
        時計.進める(Duration.ofHours(12));

        mvc.perform(get("/api/v1/journals").session(セッション)).andExpect(status().isUnauthorized());
    }

    @Test
    void 切れた後の画面の操作は_理由を示す() throws Exception {
        時計.進める(Duration.ofHours(12));

        mvc.perform(post("/accounts").session(セッション)).andExpect(redirectedUrl("/login?expired"));
        mvc.perform(get("/login?expired")).andExpect(content().string(containsString("ログインが切れたため")));
    }
}
