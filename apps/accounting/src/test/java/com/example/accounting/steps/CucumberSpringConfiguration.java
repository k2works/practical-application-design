package com.example.accounting.steps;

import com.example.accounting.testsupport.進められる時計;
import io.cucumber.spring.CucumberContextConfiguration;
import com.example.accounting.testsupport.仕訳の準備;
import java.time.Clock;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 受け入れテストは、H2 の開発環境を起動して実行する（ADR-009）。 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
public class CucumberSpringConfiguration {

    /** 経理担当者の初期パスワード。実行のたびに作る。 */
    static final String PASSWORD = UUID.randomUUID().toString();

    /** 管理部門の責任者の初期パスワード。 */
    static final String 責任者のパスワード = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void initialPasswords(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
        registry.add("accounting.initial-passwords.sekinin", () -> 責任者のパスワード);
    }

    /** アプリケーションの時計の代わりに使い、シナリオから時刻を進める。 */
    @TestConfiguration
    static class 時計の差し替え {

        @Bean
        @Primary
        進められる時計 進められる時計() {
            return new 進められる時計(Clock.system(ZoneId.of("Asia/Tokyo")));
        }
    }
}
