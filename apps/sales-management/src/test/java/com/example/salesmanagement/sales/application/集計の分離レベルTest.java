package com.example.salesmanagement.sales.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 集計の照会は、合計・前期の合計・実績の 3 本を読む。途中で計上があっても内訳の一致の表示が崩れないよう、
 * 同じ時点を見る分離レベルで実行する（IT5 の指摘 14）。
 */
class 集計の分離レベルTest {

    @Test
    void 売上の集計の照会は同じ時点で読む() {
        assertThat(分離レベル(売上の集計の照会.class)).isEqualTo(Isolation.REPEATABLE_READ);
    }

    @Test
    void 売上の明細の照会は同じ時点で読む() {
        assertThat(分離レベル(売上の明細の照会.class)).isEqualTo(Isolation.REPEATABLE_READ);
    }

    private static Isolation 分離レベル(Class<?> 型) {
        Method 照会 = Arrays.stream(型.getDeclaredMethods())
                .filter(メソッド -> "照会する".equals(メソッド.getName()))
                .findFirst().orElseThrow();
        return 照会.getAnnotation(Transactional.class).isolation();
    }
}
