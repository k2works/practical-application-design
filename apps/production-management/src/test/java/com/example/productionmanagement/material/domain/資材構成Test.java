package com.example.productionmanagement.material.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class 資材構成Test {

    private static final 標準工程 工程 = new 標準工程(List.of(new 工程コード("PRESS"), new 工程コード("ASM")));

    private final 資材構成 構成 = new 資材構成(new 製品コード("PROD-0001"), 
            new 構成の行一覧(List.of(行("PRESS", "MAT-0001"))));

    @Tag("US-43-AC3")
    @Test
    void 使う工程は_製品の標準工程の中から選ぶ() {
        構成の行 仕上の行 = 行("FINISH", "MAT-0001");

        assertThatThrownBy(() -> 構成.足せるか確かめる(仕上の行, 工程))
                .isInstanceOf(業務ルール違反.class).hasMessage("この製品の工程を選んでください");
    }

    @Test
    void 同じ工程と資材は1行だけで_工程が違えば足せる() {
        assertThatThrownBy(() -> 構成.足せるか確かめる(行("PRESS", "MAT-0001"), 工程))
                .hasMessage("同じ工程と資材は、すでに登録されています");
        assertThatCode(() -> 構成.足せるか確かめる(行("ASM", "MAT-0001"), 工程)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "0", "-1", "1.23456", "100000", "1e3", "abc"})
    void 使用量は_0より大きく小数4桁まで(String 入力) {
        assertThatThrownBy(() -> 使用量.読む(入力)).isInstanceOf(業務ルール違反.class);
    }

    private static 構成の行 行(String 工程コード, String 資材) {
        return new 構成の行(new 工程コード(工程コード), new 資材コード(資材), 使用量.読む("0.25"));
    }
}
