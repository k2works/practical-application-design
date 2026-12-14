package com.example.salesmanagement.steps;

import io.cucumber.spring.CucumberContextConfiguration;
import java.util.UUID;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 受け入れテストは、H2 の開発環境を起動して実行する（ADR-010）。 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
public class CucumberSpringConfiguration {

    /** 専務と店舗スタッフの初期パスワード。実行のたびに作る。 */
    static final String PASSWORD = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void initialPasswords(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }
}
