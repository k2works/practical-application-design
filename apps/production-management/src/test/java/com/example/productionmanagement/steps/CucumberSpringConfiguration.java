package com.example.productionmanagement.steps;

import com.example.productionmanagement.database.ProductionDatabase;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 受け入れテストは、アプリケーション用の DB 利用者で起動したシステムに、API で問い合わせる。 */
@CucumberContextConfiguration
@Import({画面の操作.class, 役割の利用者.class})
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfiguration {

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
        // HTTP で問い合わせるので、HTTPS だけで送る指定を外す。本番の指定は「本番の設定での応答Test」で確かめる。
        registry.add("server.servlet.session.cookie.secure", () -> false);
    }
}
