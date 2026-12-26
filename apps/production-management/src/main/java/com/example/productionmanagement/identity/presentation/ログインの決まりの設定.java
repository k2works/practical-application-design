package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.ロックの決まり;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 環境ごとに変えられる、ログインの決まり。 */
@Configuration
public class ログインの決まりの設定 {

    @Bean
    ロックの決まり lockRule(
            @Value("${prodmgmt.login.lock.failures}") int 回数, @Value("${prodmgmt.login.lock.duration}") Duration 期間) {
        return new ロックの決まり(回数, 期間);
    }
}
