package com.example.accounting.journal.domain;

import static com.example.accounting.journal.domain.仕訳の見本.仕訳;
import static com.example.accounting.journal.domain.仕訳の見本.借方の行;
import static com.example.accounting.journal.domain.仕訳の見本.貸借明細;
import static com.example.accounting.journal.domain.仕訳の見本.貸方の行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 仕訳の内容と、行の組み立て（ドメインモデル設計 6.4）。 */
class 仕訳の内容Test {

    @Test
    void 貸借が一致しなくても作れて_合計と差額を答える() {
        仕訳明細の集まり 明細 = 仕訳(借方の行(1, 1_100), 貸方の行(2, 1_000)).明細();

        assertThat(明細.借方の合計()).isEqualTo(金額.円(1_100));
        assertThat(明細.貸方の合計()).isEqualTo(金額.円(1_000));
        assertThat(明細.差額()).isEqualTo(new 貸借差額(金額.円(100)));
        assertThat(明細.貸借明細の件数()).isEqualTo(2);
    }

    @Test
    void 一行に借方と貸方を1件ずつ持てる() {
        仕訳明細 行 = 仕訳明細.両側(new 行番号(1),
                貸借明細(貸借区分.借方, "11410", 500), 貸借明細(貸借区分.貸方, "41110", 500));

        仕訳明細の集まり 明細 = 仕訳(行).明細();

        assertThat(明細.貸借明細の件数()).isEqualTo(2);
        assertThat(明細.差額().一致している()).isTrue();
    }

    @Test
    void 一行に同じ側を2件は持てない() {
        仕訳貸借明細 借方 = 貸借明細(貸借区分.借方, "11410", 500);

        var 一行目 = new 行番号(1);
        assertThatThrownBy(() -> 仕訳明細.両側(一行目, 借方, 借方))
                .isInstanceOf(業務ルール違反.class).hasMessage("1 つの行には、借方と貸方を 1 件ずつ入力してください。");
    }

    @Test
    void 行番号は1以上で_重ならない() {
        assertThatThrownBy(() -> new 行番号(0))
                .isInstanceOf(業務ルール違反.class).hasMessage("行番号は 1 以上にしてください。");
        var 一行目の借方 = 借方の行(1, 100);
        var 一行目の貸方 = 貸方の行(1, 100);
        assertThatThrownBy(() -> 仕訳(一行目の借方, 一行目の貸方))
                .isInstanceOf(業務ルール違反.class).hasMessage("行番号が重なっています。");
    }

    @Test
    void 明細のない内容も作れる() {
        assertThat(new 仕訳明細の集まり(List.of()).差額()).isEqualTo(new 貸借差額(金額.円(0)));
    }

    @Test
    void 摘要は前後の空白を除き_200文字まで() {
        assertThat(new 摘要("　4 月分の売上 ").値()).isEqualTo("4 月分の売上");
        assertThat(new 摘要("あ".repeat(200)).値()).hasSize(200);
        assertThatThrownBy(() -> new 摘要("　")).isInstanceOf(業務ルール違反.class).hasMessage("摘要を入力してください。");
        String 長すぎる摘要 = "あ".repeat(201);
        assertThatThrownBy(() -> new 摘要(長すぎる摘要))
                .isInstanceOf(業務ルール違反.class).hasMessage("摘要は 200 文字以内で入力してください。");
    }
}
