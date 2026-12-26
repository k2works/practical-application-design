package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * デモ環境（demo プロファイル）の起動時に、EC 商品の対応と、保留・統合待ちの EC 注文を入れる。
 * アプリケーションの手続きを通すので、取込の規則（同じ注文番号は取り込まない、対応表に無い商品は保留）が働き、
 * 二度実行しても増えない。氏名・電話・メールはすべて架空。
 */
@Component
@Profile("demo")
public class デモのEC注文 implements ApplicationRunner {

    private static final LocalDateTime 注文日時 = LocalDateTime.parse("2030-03-29T10:30:00");

    private final EC商品対応の登録 対応の登録;
    private final EC商品対応リポジトリ 対応表;
    private final EC注文の取込 取込;

    public デモのEC注文(EC商品対応の登録 対応の登録, EC商品対応リポジトリ 対応表, EC注文の取込 取込) {
        this.対応の登録 = 対応の登録;
        this.対応表 = 対応表;
        this.取込 = 取込;
    }

    @Override
    public void run(ApplicationArguments args) {
        入れる();
    }

    /** 何度呼んでも、同じ状態になる。 */
    public void 入れる() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            対応する("EC-HAM-001", "PD000007");
            対応する("EC-SAUSAGE-001", "PD000008");
            対応する("EC-GIFT-001", "PD000010");
            取り込む("EC-DEMO-0001", EC顧客.作る("青木 一郎", "aoki-ec@example.com", "090-0000-0001", true), "EC-HAM-001");
            取り込む("EC-DEMO-0002", EC顧客.作る("新規 花子", "hanako-ec@example.com", "090-0000-9901", true), "EC-NEW-777");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void 対応する(String EC商品, String 商品) {
        if (対応表.現在の対応().商品(new EC商品コード(EC商品)).isEmpty()) {
            対応の登録.登録する(new EC商品コード(EC商品), new 商品コード(商品));
        }
    }

    private void 取り込む(String 番号, EC顧客 顧客, String EC商品) {
        取込.取り込む(new EC注文番号(番号), EC注文の内容.作る(注文日時, "東京都千代田区（デモ）1-1",
                顧客, List.of(EC注文明細.作る(EC商品, 1, 1500))));
    }
}
