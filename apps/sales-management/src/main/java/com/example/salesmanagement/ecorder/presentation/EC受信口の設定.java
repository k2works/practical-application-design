package com.example.salesmanagement.ecorder.presentation;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * EC の受信口の設定。秘密は環境変数（SALES_EC_RECEIVE_SECRET）で渡し、リポジトリには書かない。
 * 未設定のままなら、受信口はすべての要求を断る。
 */
@Configuration
public class EC受信口の設定 {

    @Bean
    受信の署名検査 受信の署名検査(
            @Value("${sales.ec.receive.secret:}") String 秘密,
            @Value("${sales.ec.receive.max-skew:5m}") Duration 許すずれ) {
        return new 受信の署名検査(秘密, 許すずれ);
    }
}
