package com.example.accounting.security.presentation;

import com.example.accounting.security.application.利用者の照会;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
 * 認証の入口。ログインできるかの判断は利用者が行う。
 */
@Configuration
public class 認証の設定 {

    private static final String ログインの住所 = "/login";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        // 理由を付けたログインの画面（/login?expired）も、ログインせずに開く。
                        .requestMatchers(HttpMethod.GET, ログインの住所).permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage(ログインの住所).defaultSuccessUrl("/journals/new").permitAll())
                // ログアウトの後の画面は、ログインせずに開く。
                .logout(LogoutConfigurer::permitAll)
                // 画面はログインの画面へ移し、API は移さずに 401 か 403 を返す（端末が理由を見分けられるように）。
                .exceptionHandling(errors -> errors
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(ログインの住所), AnyRequestMatcher.INSTANCE)
                        .defaultAccessDeniedHandlerFor(
                                (request, response, denied) -> response.setStatus(HttpStatus.FORBIDDEN.value()),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        // ログインが切れた後の操作は、トークンが合わず拒否になる。理由を示し、ログインからやり直す。
                        .defaultAccessDeniedHandlerFor(
                                (request, response, denied) ->
                                        response.sendRedirect(request.getContextPath() + ログインの住所 + "?expired"),
                                AnyRequestMatcher.INSTANCE))
                .build();
    }

    @Bean
    UserDetailsService userDetailsService(利用者の照会 照会) {
        return loginId -> 照会.利用者を探す(new ログインID(loginId))
                // 停止と未設定も「いない」と同じ扱いにし、応答から区別できないようにする。
                .filter(利用者::ログインできる)
                .map(認証の設定::認証の情報)
                .orElseThrow(() -> new UsernameNotFoundException("利用者がいません"));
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
