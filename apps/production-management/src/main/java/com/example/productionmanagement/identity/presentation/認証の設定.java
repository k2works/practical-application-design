package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.ログインの制限;
import com.example.productionmanagement.identity.application.利用者の照会;
import com.example.productionmanagement.identity.domain.共用端末の決まり;
import jakarta.servlet.DispatcherType;
import java.time.Clock;
import java.util.function.Predicate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthenticatedAuthorizationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationManagers;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;

/** 認証の入口。ログインできるかの判断は利用者が行う。 */
@Configuration
public class 認証の設定 {

    private static final String ログインのパス = "/login";

    /** 自分のサーバーの資源だけを使い、ほかのサイトへの埋め込みを禁じる（フロントエンドアーキテクチャ 11）。 */
    private static final String 読み込みの制限 = "default-src 'self'; script-src 'self'; style-src 'self'; "
            + "object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

    private final 拒否の受け付け 拒否;

    認証の設定(拒否の受け付け 拒否) {
        this.拒否 = 拒否;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http, 共用端末の決まり 決まり, Clock 時計, 利用者の照会 照会) {
        共用端末の期限 期限 = new 共用端末の期限(決まり, 時計);
        return http
                .authorizeHttpRequests(認証の設定::開ける画面)
                .formLogin(form -> form
                        .loginPage(ログインのパス).successHandler(new ログインの後の処理(期限)).permitAll())
                .addFilterBefore(期限, SecurityContextHolderFilter.class)
                .addFilterBefore(new 古いログインの遮断(照会), AuthorizationFilter.class)
                .addFilterBefore(new 仮のパスワードの案内(), AuthorizationFilter.class)
                // ログアウトの後の画面は、ログインせずに開く。
                .logout(LogoutConfigurer::permitAll)
                .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(読み込みの制限)))
                // 画面はログインの画面へ移し、API は移さずに 401 を返す。
                .exceptionHandling(errors -> errors
                        .accessDeniedHandler(拒否)
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(ログインのパス), AnyRequestMatcher.INSTANCE))
                .build();
    }

    /** ログインできない利用者は、いない利用者と同じに扱う。画面にも応答の時間にも、違いを出さない。 */
    @Bean
    UserDetailsService userDetailsService(ログインの制限 制限) {
        return 入力 -> 制限.ログインできる利用者(入力)
                .map(認証の情報::作る)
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
                .requestMatchers(ログインのパス, "/css/**", "/js/**", "/actuator/health").permitAll()
                .requestMatchers("/").authenticated()
                .requestMatchers(仮のパスワードの案内.パスワードのパス).access(AuthorizationManagers.allOf(
                        AuthenticatedAuthorizationManager.authenticated(), 判定する(認証の情報::パスワードを変えられる)));
        画面ごとの操作.対応表.forEach(行 -> 要求
                .requestMatchers(行.方式(), 行.場所().toArray(String[]::new))
                .access(判定する(ログイン中 -> 認証の情報.役割(ログイン中).できる(行.許す操作()))));
        要求.anyRequest().denyAll();
    }

    private static AuthorizationManager<RequestAuthorizationContext> 判定する(Predicate<Authentication> 条件) {
        return (ログイン中, _) -> new AuthorizationDecision(条件.test(ログイン中.get()));
    }
}
