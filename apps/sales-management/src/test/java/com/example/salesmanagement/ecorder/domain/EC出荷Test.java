package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** EC 出荷から、EC への出荷通知（契約。H19：送信は製品が決まってから）の中身を作る。 */
class EC出荷Test {

    @Test
    void 出荷通知は_注文番号と配送方法と配送番号と出荷日時だけを持つ() {
        var 出荷 = new EC出荷(new EC注文番号("EC-1"), 配送方法.冷蔵便, new 配送番号("TRK-1"),
                LocalDateTime.parse("2030-04-01T10:00:00"));

        var 通知 = 出荷.出荷通知();

        assertThat(通知.注文番号()).isEqualTo("EC-1");
        assertThat(通知.配送方法()).isEqualTo("冷蔵便");
        assertThat(通知.配送番号()).isEqualTo("TRK-1");
        assertThat(通知.出荷日時()).isEqualTo(LocalDateTime.parse("2030-04-01T10:00:00"));
    }
}
