package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.ロックの決まり;
import com.example.productionmanagement.identity.domain.共用端末の決まり;
import com.example.productionmanagement.identity.domain.変えられない利用者;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 環境ごとに変えられる、ログインの決まり。 */
@Configuration
@EnableConfigurationProperties(デモの利用者.class)
public class ログインの決まりの設定 {

    @Bean
    ロックの決まり lockRule(
            @Value("${prodmgmt.login.lock.failures}") int 回数, @Value("${prodmgmt.login.lock.duration}") Duration 期間) {
        return new ロックの決まり(回数, 期間);
    }

    @Bean
    共用端末の決まり sharedTerminalRule(
            @Value("${prodmgmt.session.shared.closing-time}") String 終業,
            @Value("${prodmgmt.session.shared.max}") Duration 上限) {
        return new 共用端末の決まり(LocalTime.parse(終業), 上限);
    }

    @Bean
    変えられない利用者 protectedUsers(
            @Value("${prodmgmt.login.prefill:false}") boolean 画面に入力しておく, デモの利用者 デモの利用者) {
        return new 変えられない利用者(
                画面に入力しておく ? デモの利用者.管理者と一緒に().collect(Collectors.toSet()) : Set.of());
    }
}
