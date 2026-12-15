package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.利用者の照会;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者;
import com.example.salesmanagement.tour.MustSee;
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
 * 認証の入口。ログインできるかの判断は利用者が行う。
 */
@MustSee(topic = MustSee.題材.認証, description = "認証の入口。どの要求にログインが要るか、ログインしていないときに画面と API がどう応えるかが分かる。")
@Configuration
public class 認証の設定 {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/retail-sales").permitAll())
                // ログアウトの後の画面は、ログインせずに開く。
                .logout(LogoutConfigurer::permitAll)
                // 画面はログインの画面へ移し、API は移さずに 401 を返す。
                .exceptionHandling(errors -> errors
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"), AnyRequestMatcher.INSTANCE))
                .build();
    }

    @Bean
    UserDetailsService userDetailsService(利用者の照会 照会) {
        return loginId -> 照会.利用者を探す(new ログインID(loginId))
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
                .disabled(!利用者.ログインできる())
                .build();
    }
}
