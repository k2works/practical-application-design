package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class 勘定科目の変更Test {

    private final 勘定科目 広告費 = 勘定科目.新しく作る(
            new 勘定科目コード("62100"), new 勘定科目名("広告宣伝費"),
            new 科目の分類(取引要素区分.費用, Optional.of(費用区分.固定費)), new 表示順(62100));

    @Test
    void 名称と費用の区分と表示順を変えても_コードと区分は変わらない() {
        勘定科目 後 = 広告費.変える(new 勘定科目名("販売促進費"), Optional.of(費用区分.変動費), new 表示順(1))
                .取引先の要否(true);

        assertThat(後.コード()).isEqualTo(広告費.コード());
        assertThat(後.分類()).isEqualTo(new 科目の分類(取引要素区分.費用, Optional.of(費用区分.変動費)));
        assertThat(後.名称().値()).isEqualTo("販売促進費");
        assertThat(後.表示順().値()).isEqualTo(1);
        assertThat(後.取引先必須()).isTrue();
        assertThat(後.記録の内容().項目()).containsEntry("取引先必須", "true");
    }

    @Test
    void 費用の科目は_費用の区分をなくせない() {
        勘定科目名 名称 = 広告費.名称();
        Optional<費用区分> なし = Optional.empty();
        表示順 順 = 広告費.表示順();

        Supplier<勘定科目> 変更 = () -> 広告費.変える(名称, なし, 順);
        assertThatThrownBy(変更::get)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("費用の区分");
    }

    @Test
    void 無効にした科目は_仕訳に使えず_二度は無効にできない() {
        勘定科目 無効 = 広告費.無効にする();

        assertThat(無効.仕訳に使える()).isFalse();
        assertThat(無効.有効()).isFalse();
        assertThatThrownBy(無効::無効にする).isInstanceOf(業務ルール違反.class);
        勘定科目名 名称 = 広告費.名称();
        Optional<費用区分> 区分 = Optional.of(費用区分.固定費);
        表示順 順 = 広告費.表示順();
        Supplier<勘定科目> 変更 = () -> 無効.変える(名称, 区分, 順);
        assertThatThrownBy(変更::get)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("無効");
    }

    @Test
    void 見出しの科目は_変えられない() {
        勘定科目 見出し = new 勘定科目(
                new 勘定科目コード("40000"), new 勘定科目名("収益"),
                new 科目の分類(取引要素区分.収益, Optional.empty()), 集計区分.見出科目, new 表示順(40000), true, false);

        assertThatThrownBy(見出し::無効にする).isInstanceOf(業務ルール違反.class).hasMessageContaining("見出し");
    }
}
