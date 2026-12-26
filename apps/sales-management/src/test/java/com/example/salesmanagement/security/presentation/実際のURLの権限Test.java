package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * 実際に受け付ける URL のそれぞれに、画面の権限の行があることを確かめる（T44）。
 * 権限の網羅Test は「権限の行 → 認可Test の要求」の向き。こちらは逆向きで、新しい画面を足して画面の権限に足し忘れると、
 * 使えない画面（403）になる前に、ここで落ちる。
 */
@SpringBootTest
@ActiveProfiles("dev")
class 実際のURLの権限Test {

    /**
     * 業務の操作の権限の対象にしない URL。ログイン前に開く URL、画面ではない入口、ログインしていれば誰でも開く
     * パスワードの設定（認証の設定で「認証だけ」と決めている）、署名で呼び手を確かめる EC の受信口（ログインを使わない）。
     */
    private static final Set<String> 権限の対象にしないURL = Set.of("/login", "/", "/error", "/password", "/api/ec/orders",
            "/api/ec/order-cancellations");

    private static final AntPathMatcher 照合 = new AntPathMatcher();

    @Autowired
    @org.springframework.beans.factory.annotation.Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping 対応表;

    @Test
    void 受け付けるどの_URL_にも画面の権限の行がある() {
        List<String> 行のない要求 = 対応表.getHandlerMethods().keySet().stream()
                .flatMap(情報 -> 要求にする(情報).stream())
                .filter(要求 -> !権限の対象にしないURL.contains(要求.パス()))
                .filter(要求 -> 画面の権限.一覧.stream().noneMatch(行 -> 覆う(行, 要求)))
                .map(要求 -> 要求.方式() + " " + 要求.パス())
                .sorted()
                .toList();

        assertThat(行のない要求).as("画面の権限に行がない URL").isEmpty();
    }

    private static List<要求> 要求にする(RequestMappingInfo 情報) {
        Set<String> パス = Optional.ofNullable(情報.getPathPatternsCondition())
                .map(条件 -> 条件.getPatternValues()).orElse(Set.of());
        List<HttpMethod> 方式 = 情報.getMethodsCondition().getMethods().stream()
                .map(m -> HttpMethod.valueOf(m.name())).toList();
        List<HttpMethod> 対象 = 方式.isEmpty() ? List.of(HttpMethod.GET) : 方式;
        return パス.stream().flatMap(p -> 対象.stream().map(m -> new 要求(m, p))).toList();
    }

    private static boolean 覆う(画面の権限.要求の権限 行, 要求 要求) {
        return 行.方式().equals(要求.方式()) && 照合.match(行.パス(), 要求.パス());
    }

    private record 要求(HttpMethod 方式, String パス) {
    }
}
