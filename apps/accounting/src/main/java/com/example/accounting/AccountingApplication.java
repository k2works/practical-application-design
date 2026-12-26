package com.example.accounting;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AccountingApplication {

    /** 作成日時と更新日時は DB が付け、JVM の時刻の設定に従う。サーバーが UTC でも、日本時間で残す。 */
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(時計の設定.日本));
        SpringApplication.run(AccountingApplication.class, args);
    }
}
