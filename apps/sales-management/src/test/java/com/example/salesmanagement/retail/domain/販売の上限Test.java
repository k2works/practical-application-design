package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/** 1 回の販売で受け付ける明細の上限（M5）。 */
class 販売の上限Test {

    private static final 下書きの行 一行 = new 下書きの行(new 商品コード("PD000001"), 1);

    @Test
    void 明細は100行まで() {
        List<下書きの行> 行 = Collections.nCopies(101, 一行);
        Supplier<下書き> 作る = () -> new 下書き(行);

        assertThatThrownBy(作る::get).isInstanceOf(業務ルール違反.class).hasMessageContaining("100 行まで");
    }

    @Test
    void 下書きの数量は99999まで() {
        商品コード コード = new 商品コード("PD000001");
        Supplier<下書きの行> 作る = () -> new 下書きの行(コード, 100_000);

        assertThatThrownBy(作る::get).isInstanceOf(業務ルール違反.class).hasMessageContaining("99999 まで");
    }
}
