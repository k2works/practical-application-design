package com.example.productionmanagement;

import com.example.productionmanagement.database.ProductionDatabase;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** 手元で画面を見るための起動（./gradlew bootTestRun）。使い捨ての DB を使い、終了すると消える。 */
public final class LocalApplication {

    private LocalApplication() {
    }

    public static void main(String[] args) {
        // 手元は HTTPS ではないので、Cookie を平文でも送る。
        System.setProperty("server.servlet.session.cookie.secure", "false");
        System.setProperty("prodmgmt.login.prefill", "true");
        System.setProperty("spring.config.import", "classpath:demo-users.yaml");
        ProductionDatabase.migrate("classpath:db/seed/demo");
        ProductionDatabase.properties().forEach(System::setProperty);
        new SpringApplicationBuilder(ProductionManagementApplication.class).run(args);
    }
}
