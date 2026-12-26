package com.example.accounting;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 時計の設定。
 * 今日の日付は、サーバーの場所によらず日本の時刻で決める。
 */
@Configuration
public class 時計の設定 {

    static final ZoneId 日本 = ZoneId.of("Asia/Tokyo");

    @Bean
    Clock clock() {
        return Clock.system(日本);
    }
}
