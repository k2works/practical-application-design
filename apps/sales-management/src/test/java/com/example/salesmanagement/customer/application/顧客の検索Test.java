package com.example.salesmanagement.customer.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客の検索語;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.電話番号;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 顧客を特定する（US-08）。電話番号の下 4 桁・全桁・会員番号・氏名の一部で探せる。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("staff")
class 顧客の検索Test {

    @Autowired
    private 顧客の登録 登録;

    @Autowired
    private 顧客の検索 検索;

    @Test
    void 電話番号の下4桁と全桁で探せる() {
        String 末尾 = String.format("%04d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 10_000L);
        String 電話 = "080" + String.format("%04d", Math.abs(UUID.randomUUID().getMostSignificantBits()) % 10_000L) + 末尾;
        String 氏名 = "検索 " + UUID.randomUUID().toString().substring(0, 6);
        登録.登録する(new 顧客名(氏名), new 顧客識別(new 電話番号(電話), null));

        assertThat(検索.探す(new 顧客の検索語(末尾)).候補().stream().map(候補 -> 候補.顧客名().値())).contains(氏名);
        assertThat(検索.探す(new 顧客の検索語(電話)).候補().stream().map(候補 -> 候補.顧客名().値()))
                .containsExactly(氏名);
    }

    @Test
    void 会員番号の完全一致と氏名の一部で探せる() {
        String 会員 = "M-" + UUID.randomUUID().toString().substring(0, 8);
        String 苗字 = "苗" + UUID.randomUUID().toString().substring(0, 6);
        登録.登録する(new 顧客名(苗字 + " 太郎"), new 顧客識別(null, new 会員番号(会員)));

        assertThat(検索.探す(new 顧客の検索語(会員)).候補().stream().map(候補 -> 候補.顧客名().値()))
                .containsExactly(苗字 + " 太郎");
        assertThat(検索.探す(new 顧客の検索語(苗字)).候補().stream().map(候補 -> 候補.顧客名().値()))
                .containsExactly(苗字 + " 太郎");
    }

    @Test
    void 一致する顧客がなければ空になる() {
        assertThat(検索.探す(new 顧客の検索語("存在しない" + UUID.randomUUID())).候補()).isEmpty();
    }

    @Test
    void 販売がなければ最終来店日はない() {
        String 会員 = "M-" + UUID.randomUUID().toString().substring(0, 8);
        登録.登録する(new 顧客名("来店なし"), new 顧客識別(null, new 会員番号(会員)));

        assertThat(検索.探す(new 顧客の検索語(会員)).候補().getFirst().最終来店日()).isEmpty();
    }
}
