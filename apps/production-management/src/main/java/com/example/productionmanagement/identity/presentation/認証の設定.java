package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.利用者の照会;
import com.example.productionmanagement.identity.domain.利用者;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;

/** 認証の入口。ログインできるかの判断は利用者が行う。 */
@Configuration
public class 認証の設定 {

    private static final String ログインのパス = "/login";

    /** 自分のサーバーの資源だけを使い、ほかのサイトへの埋め込みを禁じる（フロントエンドアーキテクチャ 11）。 */
    private static final String 読み込みの制限 = "default-src 'self'; script-src 'self'; style-src 'self'; "
            + "object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .authorizeHttpRequests(認証の設定::開ける画面)
                .formLogin(form -> form.loginPage(ログインのパス).permitAll())
                // ログアウトの後の画面は、ログインせずに開く。
                .logout(LogoutConfigurer::permitAll)
                .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(読み込みの制限)))
                // 画面はログインの画面へ移し、API は移さずに 401 を返す。
                .exceptionHandling(errors -> errors
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(ログインのパス), AnyRequestMatcher.INSTANCE))
                .build();
    }

    /** ログインできない利用者は、いない利用者と同じに扱う。画面にも応答の時間にも、違いを出さない。 */
    @Bean
    UserDetailsService userDetailsService(利用者の照会 照会) {
        return 入力 -> 照会.利用者を探す(入力)
                .filter(利用者::ログインできる)
                .map(認証の設定::認証の情報)
                .orElseThrow(() -> new UsernameNotFoundException("ログインできる利用者がいません"));
    }

    /** bcrypt。方式の名前をハッシュの先頭に残し、後で方式を変えられるようにする。 */
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /** 書いていない画面は、ログインしていても開けない。 */
    private static void 開ける画面(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry 要求) {
        要求
                // エラーの画面への内部の転送は、元の要求で判定済み。
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(ログインのパス, "/css/**", "/actuator/health").permitAll()
                // 画面を足すときは、ここに 1 行ずつ足す。
                .requestMatchers("/").authenticated()
                .requestMatchers(HttpMethod.GET, "/masters/products", "/masters/products/new").authenticated()
                .requestMatchers(HttpMethod.POST, "/masters/products").authenticated()
                .requestMatchers(HttpMethod.GET, "/orders/new").authenticated()
                .requestMatchers(HttpMethod.POST, "/orders").authenticated()
                .requestMatchers(HttpMethod.GET, "/order-balance").authenticated()
                .requestMatchers(HttpMethod.POST, "/production-lots").authenticated()
                .requestMatchers(HttpMethod.POST, "/production-lots/*/schedule").authenticated()
                .requestMatchers(HttpMethod.GET, "/production-plans", "/production-plans/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/production-plans/*/confirm").authenticated()
                .requestMatchers(HttpMethod.GET, "/work-instructions", "/work-instructions/*").authenticated()
                .requestMatchers(HttpMethod.GET, "/production-lots/*/results/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/production-lots/*/results/*").authenticated()
                .requestMatchers(HttpMethod.GET, "/inspections", "/production-lots/*/inspection").authenticated()
                .requestMatchers(HttpMethod.POST, "/production-lots/*/inspection").authenticated()
                .requestMatchers(HttpMethod.GET, "/stocks").authenticated()
                .requestMatchers(HttpMethod.GET, "/shipping-instructions", "/shipping-instructions/*/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/shipping-instructions/*/*").authenticated()
                .requestMatchers(HttpMethod.GET, "/deliveries", "/deliveries/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/deliveries/*").authenticated()
                .anyRequest().denyAll();
    }

    private static UserDetails 認証の情報(利用者 利用者) {
        return User.withUsername(利用者.ログインID().値())
                .password(利用者.ハッシュ().値())
                .build();
    }
}
