package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import org.junit.jupiter.api.Test;

class 統合の候補Test {

    private static final 顧客番号 花子 = new 顧客番号("CST000001");
    private static final 顧客番号 太郎 = new 顧客番号("CST000002");

    @Test
    void どちらも一致しない候補は作れない() {
        assertThatThrownBy(() -> new 統合の候補(花子, false, false)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 電話だけ一致の候補と_メールだけ一致の候補が_別の顧客なら_2_件() {
        統合の候補の一覧 一覧 = 統合の候補の一覧.作る(List.of(花子), List.of(太郎));

        assertThat(一覧.候補()).containsExactly(
                new 統合の候補(花子, true, false), new 統合の候補(太郎, false, true));
    }

    @Test
    void 同じ顧客が_電話とメールの両方で一致したら_1_件にまとめる() {
        統合の候補の一覧 一覧 = 統合の候補の一覧.作る(List.of(花子, 太郎), List.of(花子));

        assertThat(一覧.候補()).containsExactly(
                new 統合の候補(花子, true, true), new 統合の候補(太郎, true, false));
    }

    @Test
    void 一致が無ければ_候補は空で_新規の顧客にする() {
        統合の候補の一覧 一覧 = 統合の候補の一覧.作る(List.of(), List.of());

        assertThat(一覧.空か()).isTrue();
    }
}
