package com.example.productionmanagement;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 業務の日時は日本時間で扱う。サーバーの時間帯には依存しない。 */
@Configuration
public class 時刻の設定 {

    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Asia/Tokyo"));
    }
}
