package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.利用者の照会;
import com.example.salesmanagement.security.application.認可の照会;
import com.example.salesmanagement.security.domain.セッションの長さ;
import com.example.salesmanagement.security.domain.ロックの規則;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import jakarta.servlet.DispatcherType;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.security.Principal;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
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

/**
 * 認証と認可の入口。ログインできるかは利用者が、操作できるかは操作許可ポリシーが判断する。
 */
@MustSee(topic = MustSee.題材.認証, description = "認証の入口。どの要求にログインが要るか、ログインしていないときに画面と API がどう応えるかが分かる。")
@Configuration
public class 認証の設定 {

    private static final String ログインのパス = "/login";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, 認可の照会 認可, 利用者の照会 照会, セッションの長さ 長さ) {
        return http
                .authorizeHttpRequests(requests -> {
                    requests.requestMatchers("/actuator/health", "/actuator/health/**").permitAll();
                    // ロックや失敗を示すログインの画面は、問い合わせの文字列が付く。
                    requests.requestMatchers(ログインのパス).permitAll();
                    // エラーの画面への内部の転送は、元の要求で判定済み。
                    requests.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
                    requests.requestMatchers("/", "/password", "/js/**", "/css/**").authenticated();
                    画面の権限.一覧.forEach(権限 -> requests
                            .requestMatchers(権限.方式(), 権限.パス())
                            .access(操作の判定(認可, 権限.操作())));
                    requests.anyRequest().denyAll();
                })
                .formLogin(form -> form.loginPage(ログインのパス)
                        .successHandler(new ログイン後の扱い(照会, 長さ))
                        .failureHandler(失敗の行き先())
                        .permitAll())
                // ログアウトの後の画面は、ログインせずに開く。
                .logout(LogoutConfigurer::permitAll)
                // 画面はログインの画面へ移し、API は移さずに 401 を返す。
                .exceptionHandling(errors -> errors
                        .accessDeniedHandler(拒否の扱い(認可))
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(ログインのパス), AnyRequestMatcher.INSTANCE))
                .build();
    }

    /** 初回のパスワードを設定していない利用者は、画面なら設定の画面へ移す。 */
    private static AccessDeniedHandler 拒否の扱い(認可の照会 認可) {
        AccessDeniedHandler 拒否 = new AccessDeniedHandlerImpl();
        return (要求, 応答, 理由) -> {
            Principal 利用者 = 要求.getUserPrincipal();
            boolean 画面の要求 = !要求.getRequestURI().startsWith(要求.getContextPath() + "/api/");
            if (利用者 != null && 画面の要求 && 認可.初回設定が必要か(new ログインID(利用者.getName()))) {
                応答.sendRedirect(要求.getContextPath() + "/password");
                return;
            }
            拒否.handle(要求, 応答, 理由);
        };
    }

    private static AuthenticationFailureHandler 失敗の行き先() {
        ExceptionMappingAuthenticationFailureHandler 行き先 = new ExceptionMappingAuthenticationFailureHandler();
        行き先.setDefaultFailureUrl("/login?error");
        行き先.setExceptionMappings(Map.of(LockedException.class.getName(), "/login?locked"));
        return 行き先;
    }

    private static AuthorizationManager<RequestAuthorizationContext> 操作の判定(認可の照会 認可, 操作 操作) {
        return (認証, 要求) -> {
            Authentication 利用者 = 認証.get();
            boolean ログイン済み = 利用者.isAuthenticated() && !(利用者 instanceof AnonymousAuthenticationToken);
            return new AuthorizationDecision(ログイン済み && 認可.許すか(new ログインID(利用者.getName()), 操作));
        };
    }

    @Bean
    ロックの規則 lockRule(
            @Value("${sales.login.lock.max-failures:5}") int 上限の回数,
            @Value("${sales.login.lock.duration:15m}") Duration ロックする時間) {
        return new ロックの規則(上限の回数, ロックする時間);
    }

    @Bean
    セッションの長さ sessionLength(
            @Value("${sales.session.timeout.shop:8h}") Duration 店頭,
            @Value("${sales.session.timeout.office:30m}") Duration 事務) {
        return new セッションの長さ(店頭, 事務);
    }

    @Bean
    UserDetailsService userDetailsService(利用者の照会 照会, ロックの規則 規則, Clock 時計) {
        return loginId -> 照会.利用者を探す(new ログインID(loginId))
                .map(利用者 -> 認証の情報(利用者, 利用者.ロックされている(LocalDateTime.now(時計), 規則)))
                .orElseThrow(() -> new UsernameNotFoundException("利用者がいません"));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private static UserDetails 認証の情報(利用者 利用者, boolean ロック中) {
        return User.withUsername(利用者.ログインID().値())
                .password(利用者.ハッシュ().値())
                .disabled(!利用者.ログインできる())
                .accountLocked(ロック中)
                .build();
    }
}
