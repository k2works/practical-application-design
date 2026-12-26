package com.example.accounting.security.presentation;

import com.example.accounting.security.application.ログインの受付;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.ロックの規則;
import com.example.accounting.security.domain.利用者;
import java.time.Clock;
import java.time.Duration;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;

/**
 * 認証の入口。ログインできるかの判断は利用者が行う。
 */
@Configuration
public class 認証の設定 {

    private static final String ログインの住所 = "/login";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ログインの受付 受付, ログインの上限 上限) {
        return http
                .addFilterBefore(上限, SecurityContextHolderFilter.class)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        // 理由を付けたログインの画面（/login?expired）も、ログインせずに開く。
                        .requestMatchers(HttpMethod.GET, ログインの住所).permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage(ログインの住所).successHandler(成功の扱い(上限, 受付))
                        .failureHandler(失敗の扱い(受付)).permitAll())
                // ログアウトの後の画面は、ログインせずに開く。
                .logout(LogoutConfigurer::permitAll)
                // 画面はログインの画面へ移し、API は移さずに 401 か 403 を返す（端末が理由を見分けられるように）。
                .exceptionHandling(errors -> errors
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(ログインの住所), AnyRequestMatcher.INSTANCE)
                        .accessDeniedHandler(new 拒否の応答(ログインの住所 + "?expired")))
                .build();
    }

    /** パスワードが正しくても、確かめている間にロックされていれば拒否する。 */
    @Bean
    AuthenticationProvider authenticationProvider(ログインの受付 受付, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(loginId -> 認証の情報を探す(受付, loginId));
        provider.setPasswordEncoder(encoder);
        provider.setPostAuthenticationChecks(user -> {
            if (!受付.成功する(new ログインID(user.getUsername()))) {
                throw new LockedException("ログインを受け付けられません");
            }
        });
        return provider;
    }

    @Bean
    ロックの規則 lockRule(
            @Value("${accounting.login.max-failures}") int 回数,
            @Value("${accounting.login.lock-duration}") Duration 長さ) {
        return new ロックの規則(回数, 長さ);
    }

    @Bean
    ログインの上限 loginLimit(@Value("${accounting.login.max-duration}") Duration 長さ, Clock clock) {
        return new ログインの上限(長さ, clock);
    }

    /** フィルターは認証の中だけで動かし、サーブレットには登録しない。 */
    @Bean
    FilterRegistrationBean<ログインの上限> loginLimitRegistration(ログインの上限 上限) {
        FilterRegistrationBean<ログインの上限> 登録 = new FilterRegistrationBean<>(上限);
        登録.setEnabled(false);
        return 登録;
    }

    private static AuthenticationSuccessHandler 成功の扱い(ログインの上限 上限, ログインの受付 受付) {
        SavedRequestAwareAuthenticationSuccessHandler 画面へ移す = new SavedRequestAwareAuthenticationSuccessHandler();
        画面へ移す.setDefaultTargetUrl("/");
        return (request, response, authentication) -> {
            上限.ログインを覚える(request.getSession());
            受付.ログインできる利用者(new ログインID(authentication.getName()))
                    .ifPresent(利用者 -> ログインの覚え.覚える(request.getSession(), 利用者.ハッシュ()));
            画面へ移す.onAuthenticationSuccess(request, response, authentication);
        };
    }

    /** 停止、未設定、ロック中も「いない」と同じ扱いにし、応答の内容と時間から区別できないようにする。 */
    private static UserDetails 認証の情報を探す(ログインの受付 受付, String loginId) {
        return 受付.ログインできる利用者(new ログインID(loginId))
                .map(認証の設定::認証の情報)
                .orElseThrow(() -> new UsernameNotFoundException("利用者がいません"));
    }

    /** 失敗を残してから、理由を区別しない画面へ移す。DB の障害などは、利用者の失敗に数えない。 */
    private static AuthenticationFailureHandler 失敗の扱い(ログインの受付 受付) {
        AuthenticationFailureHandler 画面へ移す = new SimpleUrlAuthenticationFailureHandler(ログインの住所 + "?error");
        return (request, response, exception) -> {
            if (!(exception instanceof AuthenticationServiceException)) {
                受付.失敗する(new ログインID(Objects.requireNonNullElse(request.getParameter("username"), "").trim()));
            }
            画面へ移す.onAuthenticationFailure(request, response, exception);
        };
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private static UserDetails 認証の情報(利用者 利用者) {
        return User.withUsername(利用者.ログインID().値())
                .password(利用者.ハッシュ().値())
                .build();
    }
}
