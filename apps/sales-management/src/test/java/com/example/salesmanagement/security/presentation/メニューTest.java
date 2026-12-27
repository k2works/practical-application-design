package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 役割で使える画面だけがメニューに出る（US-24、UI 設計 5.1）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class メニューTest {

    private static final Pattern メニューの中 = Pattern.compile("(?s)<nav class=\"menu\".*?</nav>");
    private static final Pattern 行き先 = Pattern.compile("href=\"([^\"]+)\"");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void 役割ごとの利用者を用意する() {
        利用者の準備.用意する(jdbc, "menu-staff", "有効", "店舗スタッフ");
        利用者の準備.用意する(jdbc, "menu-management", "有効", "経営");
        利用者の準備.用意する(jdbc, "menu-admin", "有効", "管理者");
        利用者の準備.用意する(jdbc, "menu-none", "有効", "経理");
        利用者の準備.用意する(jdbc, "menu-factory", "有効", "工場");
        利用者の準備.用意する(jdbc, "menu-ec", "有効", "EC 担当");
    }

    static Stream<Arguments> 役割ごとのメニュー() {
        List<String> 店舗 = List.of(
                "/retail-sales", "/customers", "/proposals", "/retail-sales/backfill", "/retail-sales/cancel");
        List<String> 経営 = List.of(
                "/products", "/gift-sets", "/stock/arrivals/new", "/stock/allocations/new", "/stock/productions/new",
                "/stock/stocktakes/new", "/stock/inventory", "/stock/expiry-alerts", "/stock/expiry-thresholds",
                "/product-plans", "/prototypes", "/sales-responses", "/ec-orders", "/ec-product-mappings",
                "/sales-dashboard");
        List<String> 管理者の業務 = Stream.concat(Stream.concat(経営.stream().filter(画面 -> !"/sales-dashboard".equals(画面)),
                Stream.of("/ec-customers", "/ec-shipments", "/ec-deliveries")),
                Stream.of("/sales-dashboard")).toList();
        List<String> 管理者 = Stream.of(店舗, 管理者の業務, List.of("/users", "/audit-logs")).flatMap(List::stream).toList();
        return Stream.of(
                Arguments.of("menu-staff", 店舗),
                Arguments.of("menu-factory",
                        List.of("/stock/arrivals/new", "/stock/allocations/new", "/stock/productions/new",
                        "/stock/stocktakes/new", "/stock/inventory", "/stock/expiry-alerts", "/prototypes")),
                Arguments.of("menu-ec",
                        List.of("/ec-orders", "/ec-product-mappings", "/ec-customers", "/ec-shipments",
                        "/ec-deliveries")),
                Arguments.of("menu-management", 経営),
                Arguments.of("menu-admin", 管理者));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("役割ごとのメニュー")
    void メニューには使える画面だけが出る(String loginId, List<String> 期待) throws Exception {
        String 本文 = 開く(loginId, 期待.get(0));

        assertThat(メニューの中.matcher(本文).results()
                .flatMap(メニュー -> 行き先.matcher(メニュー.group()).results())
                .map(一致 -> 一致.group(1)))
                .containsExactlyElementsOf(期待);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("役割ごとのメニュー")
    void メニューの画面はすべて開ける(String loginId, List<String> 期待) {
        assertThat(期待).isNotEmpty().allSatisfy(画面 -> assertThat(開く(loginId, 画面)).contains("<h1>"));
    }

    @Test
    void ログイン後は使える最初の画面へ進む() throws Exception {
        mvc.perform(get("/").with(user("menu-staff"))).andExpect(redirectedUrl("/retail-sales"));
        mvc.perform(get("/").with(user("menu-management"))).andExpect(redirectedUrl("/products"));
    }

    @Test
    void 使える画面がなければその旨を示す() throws Exception {
        assertThat(開く("menu-none", "/")).contains("使える画面がありません", "ログアウト");
    }

    private String 開く(String loginId, String 画面) throws Exception {
        return mvc.perform(get(画面).with(user(loginId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
    }
}
