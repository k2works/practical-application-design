package com.example.productionmanagement.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.function.Supplier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 顧客の発注条件の決まり（US-03、ドメインモデル 7.2）。 */
class 顧客の内容Test {

    private static final 納期条件 指定日 = new 納期条件(納期条件区分.納品指定日, null);
    private static final 納期条件 七日後 = new 納期条件(納期条件区分.発注日起算, new 日数(7));

    @Test
    void 区分ごとに決まった組合せで作れ_納期の決め方を説明できる() {
        assertThat(new 顧客の内容(" 卸売 ", 顧客区分.卸売企業, 発注方式.月次依頼, 指定日).名称()).isEqualTo("卸売");
        assertThat(new 顧客の内容("X 社", 顧客区分.X社PB, 発注方式.週次発注, 七日後).納期().説明()).isEqualTo("発注日から 7 日");
        assertThat(指定日.説明()).isEqualTo("納品指定日");
    }

    @Test
    void 決まっていない組合せは断る() {
        断られる(() -> new 顧客の内容("A", 顧客区分.卸売企業, 発注方式.週次発注, 七日後), "卸売企業の発注方式は、月次依頼にしてください");
        断られる(() -> new 顧客の内容("A", 顧客区分.X社PB, 発注方式.月次依頼, 指定日), "X社PBの発注方式は、週次発注にしてください");
        断られる(() -> new 顧客の内容("A", 顧客区分.卸売企業, 発注方式.月次依頼, 七日後),
                "月次依頼の納期の決め方は、納品指定日にしてください");
        断られる(() -> new 顧客の内容("A", 顧客区分.X社PB, 発注方式.週次発注, 指定日),
                "週次発注の納期の決め方は、発注日起算にしてください");
    }

    @Test
    void 納期日数は_発注日起算のときだけ持つ() {
        日数 三日 = new 日数(3);
        断られる(() -> new 納期条件(納期条件区分.発注日起算, null), "納期日数を入力してください");
        断られる(() -> new 納期条件(納期条件区分.納品指定日, 三日), "納期日数は、納期の決め方が発注日起算のときだけ入力してください");
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "' 99 ', 99"})
    void 日数は_0日から99日まで読める(String 入力, int 値) {
        assertThat(日数.読む("納期日数", 入力)).isEqualTo(new 日数(値));
    }

    @Tag("US-04-AC1")
    @ParameterizedTest
    @ValueSource(strings = {"-1", "100", "七", "1.5"})
    void 範囲の外と整数でない日数は断る(String 入力) {
        断られる(() -> 日数.読む("納期日数", 入力), "納期日数は、0〜99 の整数で入力してください");
    }

    private static void 断られる(Supplier<?> 操作, String 理由) {
        assertThatThrownBy(操作::get).isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }
}
