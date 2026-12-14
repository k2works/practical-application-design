package com.example.salesmanagement;

import org.springframework.boot.SpringApplication;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SalesManagementApplication {

    /** 業務の日付は日本時間で決める。 */
    @Bean
    Clock 時計() {
        return Clock.system(ZoneId.of("Asia/Tokyo"));
    }

    public static void main(String[] args) {
        SpringApplication.run(SalesManagementApplication.class, args);
    }
}
