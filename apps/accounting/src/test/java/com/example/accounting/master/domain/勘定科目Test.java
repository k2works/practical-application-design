package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 勘定科目の登録（US-01）。 */
class 勘定科目Test {

    private static final 勘定科目名 広告宣伝費 = new 勘定科目名("広告宣伝費");
    private static final 科目の分類 固定費 = new 科目の分類(取引要素区分.費用, Optional.of(費用区分.固定費));

    @Test
    void 新しい科目は仕訳に使える計上科目になり_大分類の下に置く() {
        勘定科目 科目 = 勘定科目.新しく作る(new 勘定科目コード("62100"), 広告宣伝費, 固定費, new 表示順(520));

        assertThat(科目.集計()).isEqualTo(集計区分.計上科目);
        assertThat(科目.表示順()).isEqualTo(new 表示順(520));
        assertThat(科目.パス()).isEqualTo("60000~62100");
    }

    @Test
    void コードの先頭と区分が合わない科目は作れない() {
        var 資産のコード = new 勘定科目コード("11100");
        var 先頭の表示順 = new 表示順(1);
        assertThatThrownBy(() -> 勘定科目.新しく作る(資産のコード, 広告宣伝費, 固定費, 先頭の表示順))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("1 で始まるコードは「資産」の科目です。コードか区分を直してください。");
    }

    @Test
    void 九で始まるコードは_2桁の大分類を理由に示す() {
        var 特別利益のコード = new 勘定科目コード("91001");
        var 順 = new 表示順(1);
        assertThatThrownBy(() -> 勘定科目.新しく作る(特別利益のコード, 広告宣伝費, 固定費, 順))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("91 で始まるコードは「収益」の科目です。コードか区分を直してください。");
    }

    @Test
    void 表示順は1以上で_決めなければコードと同じ値にする() {
        assertThat(表示順.コードと同じ(new 勘定科目コード("62100"))).isEqualTo(new 表示順(62100));
        assertThatThrownBy(() -> new 表示順(0))
                .isInstanceOf(業務ルール違反.class).hasMessage("表示順は 1 以上の整数で入力してください。");
    }
}
