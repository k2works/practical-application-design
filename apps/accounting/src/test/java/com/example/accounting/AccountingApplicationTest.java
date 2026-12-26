package com.example.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.TimeZone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;

/** サーバーの時刻の設定によらず、日本時間で動く。DB が付ける作成日時も、JVM の時刻の設定に従う。 */
class AccountingApplicationTest {

    private final TimeZone 元の設定 = TimeZone.getDefault();

    @BeforeEach
    void サーバーをUTCにする() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void 時刻の設定を戻す() {
        TimeZone.setDefault(元の設定);
    }

    @Test
    void サーバーがUTCでも_日本時間で動く() {
        SpringApplication.withHook(application -> new 起動したら閉じる(), () -> AccountingApplication.main(
                new String[] {"--spring.profiles.active=dev", "--server.port=0"}));

        assertThat(TimeZone.getDefault().getID()).isEqualTo("Asia/Tokyo");
    }

    private static final class 起動したら閉じる implements SpringApplicationRunListener {

        @Override
        public void ready(ConfigurableApplicationContext context, java.time.Duration timeTaken) {
            context.close();
        }
    }
}
