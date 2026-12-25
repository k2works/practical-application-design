package com.example.accounting.journal.domain;

import static com.example.accounting.journal.domain.仕訳の見本.乱数の仕訳;
import static com.example.accounting.journal.domain.仕訳の見本.仕訳;
import static com.example.accounting.journal.domain.仕訳の見本.借方の行;
import static com.example.accounting.journal.domain.仕訳の見本.貸方の行;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.testsupport.性質;
import org.junit.jupiter.api.Test;

/** 確定できるのは、貸借が一致し、明細が 2 件以上ある仕訳だけ（US-10）。 */
class 仕訳確定ポリシーTest {

    private final 仕訳確定ポリシー ポリシー = new 仕訳確定ポリシー();

    @Test
    void 貸借が一致すれば確定できる() {
        assertThat(ポリシー.判定する(仕訳(借方の行(1, 1_100), 貸方の行(2, 1_000), 貸方の行(3, 100))))
                .isEqualTo(判定結果.満たす());
    }

    @Test
    void 一致しなければ差額と多い側を理由に示す() {
        assertThat(ポリシー.判定する(仕訳(借方の行(1, 11_000), 貸方の行(2, 10_000))).理由())
                .containsExactly("貸借が一致していません。借方が 1,000 円多くなっています。");
        assertThat(ポリシー.判定する(仕訳(借方の行(1, 10_000), 貸方の行(2, 11_000))).理由())
                .containsExactly("貸借が一致していません。貸方が 1,000 円多くなっています。");
    }

    @Test
    void 明細が足りなければ_満たさない理由をすべて示す() {
        assertThat(ポリシー.判定する(仕訳()).理由())
                .containsExactly("借方と貸方の明細を、合わせて 2 件以上入力してください。");
        assertThat(ポリシー.判定する(仕訳(借方の行(1, 100))).理由())
                .containsExactly("貸借が一致していません。借方が 100 円多くなっています。",
                        "借方と貸方の明細を、合わせて 2 件以上入力してください。");
    }

    /** P-1。 */
    @Test
    void 合計が等しいときだけ確定でき_1円でもずれると確定できない() {
        性質.いつも成り立つ(乱数 -> {
            assertThat(ポリシー.判定する(乱数の仕訳(乱数, 0)).確定できる()).isTrue();
            assertThat(ポリシー.判定する(乱数の仕訳(乱数, 1)).確定できる()).isFalse();
            assertThat(ポリシー.判定する(乱数の仕訳(乱数, -1)).確定できる()).isFalse();
        });
    }
}
