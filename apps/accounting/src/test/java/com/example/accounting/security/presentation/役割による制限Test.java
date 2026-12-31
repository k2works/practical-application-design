package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作を問わない;
import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.画面の呼び出し;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.util.ServletRequestPathUtils;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/** 許していない操作は、画面からも API の直接の呼び出しからも拒否し、監査に残す（US-25、NFR-S-10）。 */
@SpringBootTest
@ActiveProfiles("dev")
class 役割による制限Test {

    private static final List<String> 役割の利用者 = List.of("keiri", "sekinin", "社長", "税理士", "企画・開発担当者");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping 入口の一覧;

    private MockMvc mvc;

    @BeforeEach
    void 役割の利用者を足す() {
        役割の見本.足す(jdbcTemplate);
        mvc = 画面の呼び出し.用意する(context);
    }

    @AfterEach
    void 記録を戻す() {
        役割の見本.消す(jdbcTemplate);
    }

    @ParameterizedTest
    @CsvSource({
        "GET,  /journals/new,             keiri sekinin",
        "POST, /api/v1/journals,          keiri sekinin",
        "POST, /api/v1/journals/1/confirm, keiri sekinin",
        "GET,    /api/v1/journals/entry-date, keiri sekinin",
        "PUT,    /api/v1/journals/1,       keiri sekinin",
        "DELETE, /api/v1/journals/1,       keiri sekinin",
        "GET,  /journals,                  keiri sekinin 社長 税理士",
        "GET,  /journals.csv,              keiri sekinin 社長 税理士",
        "POST, /journals/confirm-check,    keiri sekinin",
        "POST, /journals/confirm,          keiri sekinin",
        "GET,  /journals/99999/edit,       keiri sekinin",
        "GET,  /journals/99999/copy,       keiri sekinin",
        "GET,  /journals/99999/correction, keiri sekinin",
        "POST, /api/v1/journals/99999/correction, keiri sekinin",
        "GET,  /opening-balance,          keiri sekinin",
        "POST, /api/v1/opening-balance,   keiri sekinin",
        "GET,  /trial-balance,            keiri sekinin 社長 税理士",
        "GET,  /ledger,                   keiri sekinin 社長 税理士",
        "GET,  /ledger.csv,               keiri sekinin 社長 税理士",
        "GET,  /financial-statements,     keiri sekinin 社長 税理士",
        "POST, /financial-statements/print, keiri sekinin 社長 税理士",
        "GET,  /closing,                  keiri sekinin 社長",
        "GET,  /closing/2027/1,           keiri sekinin 社長",
        "POST, /closing/2027/1/request,   keiri sekinin",
        "POST, /closing/2027/1/withdraw,  keiri sekinin",
        "POST, /closing/2027/1/approve,   社長",
        "POST, /closing/2027/1/reject,    社長",
        "GET,  /trial-balance.csv,        keiri sekinin 社長 税理士",
        "POST, /trial-balance/print,      keiri sekinin 社長 税理士",
        "POST, /ledger/print,             keiri sekinin 社長 税理士",
        "GET,  /accounts,                 keiri sekinin 社長",
        "POST, /accounts,                 keiri sekinin",
        "GET,  /accounts/99999,           keiri sekinin",
        "POST, /accounts/99999,           keiri sekinin",
        "GET,  /accounts/99999/deactivate, keiri sekinin",
        "POST, /accounts/99999/deactivate, keiri sekinin",
        "GET,  /products,                 keiri sekinin 社長",
        "POST, /products,                 keiri sekinin",
        "GET, /products/99999, keiri sekinin",
        "POST, /products/99999, keiri sekinin",
        "GET, /products/99999/deactivate, keiri sekinin",
        "POST, /products/99999/deactivate, keiri sekinin",
        "GET, /products/99999/activate, keiri sekinin",
        "POST, /products/99999/activate, keiri sekinin",
        "GET,  /partners,                 keiri sekinin 社長",
        "POST, /partners,                 keiri sekinin",
        "GET, /partners/99999, keiri sekinin",
        "POST, /partners/99999, keiri sekinin",
        "GET, /partners/99999/deactivate, keiri sekinin",
        "POST, /partners/99999/deactivate, keiri sekinin",
        "GET, /partners/99999/activate, keiri sekinin",
        "GET,  /journals/99999,           keiri sekinin 社長 税理士",
        "POST, /partners/99999/activate, keiri sekinin",
        "GET,  /fiscal-periods,           sekinin 社長",
        "POST, /fiscal-periods,           sekinin",
        "GET,  /financial-statements.csv, keiri sekinin 社長 税理士",
        "GET,  /account-balances.csv,     keiri sekinin 社長 税理士",
        "GET,  /imports,                  keiri sekinin",
        "GET,  /imports/template.csv,     keiri sekinin",
        "POST, /imports/check,            keiri sekinin",
        "POST, /imports,                  keiri sekinin",
        "GET,  /imports/IM-000000-000/cancel, keiri sekinin",
        "POST, /imports/IM-000000-000/cancel, keiri sekinin",
        "GET,  /audit-logs,               sekinin 社長",
        "GET,  /audit-logs/99999,         sekinin 社長",
        "GET,  /audit-logs.csv,           sekinin",
        "GET,  /users,                    sekinin",
        "POST, /users,                    sekinin",
        "POST, /users/nobody/password,    sekinin",
        "GET,  /users/nobody/password,    sekinin",
        "GET,  /users/nobody/role,        sekinin",
        "POST, /users/nobody/role,        sekinin",
        "GET,  /users/nobody/deactivate,  sekinin",
        "POST, /users/nobody/deactivate,  sekinin",
        "GET,  /users/nobody/activate,    sekinin",
        "POST, /users/nobody/activate,    sekinin",
        "GET,  /users/nobody/profile,     sekinin",
        "POST, /users/nobody/profile,     sekinin",
        "GET,  /accounts/99999/activate,  keiri sekinin",
        "POST, /accounts/99999/activate,  keiri sekinin"
    })
    void 許した役割だけが使える(String method, String path, String 許した利用者) {
        assertThat(役割の利用者.stream().filter(利用者 -> 呼び出す(method, path, 利用者) != 403))
                .containsExactly(許した利用者.split(" "));

        assertThat(監査の読み取り.すべて(jdbcTemplate)).filteredOn(行 -> 行.endsWith("/拒否/失敗"))
                .hasSize(役割の利用者.size() - 許した利用者.split(" ").length);
        assertThat(jdbcTemplate.queryForList(
                "SELECT DISTINCT \"備考\" FROM \"監査ログデータ\" WHERE \"操作\" = '拒否'", String.class))
                .containsExactly(method + " " + path);
    }

    /** 宣言を忘れた入口は、実行すると拒否になる。忘れたことを、ここで先に見つける。 */
    @Test
    void すべての入口が_必要な操作を宣言している() {
        assertThat(自分の入口()).hasSizeGreaterThan(8).allMatch(入口 ->
                入口.hasMethodAnnotation(必要な操作.class) != 入口.hasMethodAnnotation(操作を問わない.class));
    }

    /** 宣言した操作が合っているかは、上の表で確かめる。表に足し忘れた入口を、ここで見つける。 */
    @Test
    void 操作を宣言した入口は_すべて役割ごとの表に載っている() throws Exception {
        Set<Method> 表の入口 = new HashSet<>();
        for (String 行 : 役割ごとの表()) {
            String[] 列 = 行.split(",");
            表の入口.add(呼ばれる入口(列[0].trim(), 列[1].trim()));
        }

        assertThat(自分の入口().filter(入口 -> 入口.hasMethodAnnotation(必要な操作.class)).map(HandlerMethod::getMethod))
                .isNotEmpty().allSatisfy(入口 -> assertThat(表の入口).contains(入口));
    }

    /** 操作を問わない入口は、誰でも使えるので、増やすときはここに足して見直す。 */
    @Test
    void 操作を問わない入口は_決めたものだけ() {
        assertThat(自分の入口().filter(入口 -> 入口.hasMethodAnnotation(操作を問わない.class))
                        .map(入口 -> 入口.getBeanType().getSimpleName()).distinct())
                .containsExactlyInAnyOrder("ログイン画面", "パスワード設定画面", "パスワード変更画面", "最初の画面");
    }

    private static String[] 役割ごとの表() throws NoSuchMethodException {
        return 役割による制限Test.class
                .getDeclaredMethod("許した役割だけが使える", String.class, String.class, String.class)
                .getAnnotation(CsvSource.class).value();
    }

    private Method 呼ばれる入口(String method, String path) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        ServletRequestPathUtils.parseAndCache(request);
        return ((HandlerMethod) Objects.requireNonNull(入口の一覧.getHandler(request)).getHandler()).getMethod();
    }

    private Stream<HandlerMethod> 自分の入口() {
        return 入口の一覧.getHandlerMethods().values().stream()
                .filter(入口 -> 入口.getBeanType().getPackageName().startsWith("com.example.accounting"));
    }

    /** ログインが切れたときの 403 には本文がない。端末は、本文で見分ける。 */
    @Test
    void APIの拒否は_理由を返す() throws Exception {
        mvc.perform(post("/api/v1/journals").with(user("税理士")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.detail").value("この操作を行う権限がありません。"));

        mvc.perform(post("/api/v1/journals").with(user("keiri")))
                .andExpect(status().isForbidden()).andExpect(content().string(""));
    }

    @Test
    void 役割を変えると_次の操作から変わる() {
        assertThat(呼び出す("GET", "/journals/new", "税理士")).isEqualTo(403);

        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"役割\" = '経理担当者' WHERE \"ログインID\" = '税理士'");

        assertThat(呼び出す("GET", "/journals/new", "税理士")).isEqualTo(200);
    }

    @ParameterizedTest
    @CsvSource({"keiri, /journals/new", "sekinin, /journals/new", "社長, /trial-balance", "税理士, /trial-balance"})
    void 先頭の住所から入ると_役割の最初の画面へ移る(String 利用者, String 画面) throws Exception {
        mvc.perform(get("/").with(user(利用者))).andExpect(redirectedUrl(画面));
    }

    @Test
    void 使える画面のない役割は_先頭の住所で理由を示して断る() throws Exception {
        mvc.perform(get("/").with(user("企画・開発担当者")))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("今の役割で使える画面は、まだありません")));
    }

    @Test
    void メニューには_使える画面だけを出す() throws Exception {
        mvc.perform(get("/trial-balance").with(user("税理士")))
                .andExpect(content().string(containsString(">試算表</a>")))
                .andExpect(content().string(not(containsString("仕訳入力"))))
                .andExpect(content().string(not(containsString("会計期間</a>"))))
                .andExpect(content().string(containsString("税理士（税理士）")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/accounts", "/fiscal-periods"})
    void 照会だけの役割には_入力の欄を出さない(String path) throws Exception {
        String 入力の欄 = "action=\"" + path + "\"";

        mvc.perform(get(path).with(user("社長"))).andExpect(content().string(not(containsString(入力の欄))));
        mvc.perform(get(path).with(user("sekinin"))).andExpect(content().string(containsString(入力の欄)));
    }

    private int 呼び出す(String method, String path, String 利用者) {
        return MockMvcTester.create(mvc).perform(request(HttpMethod.valueOf(method), path)
                        .with(user(利用者)).with(csrf())
                        .param("startDate", "").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .getResponse().getStatus();
    }
}
