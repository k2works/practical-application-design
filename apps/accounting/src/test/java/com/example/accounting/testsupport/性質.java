package com.example.accounting.testsupport;

import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.SplittableRandom;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;

/**
 * 性質テストの実行。
 * 乱数で作った多くの入力で、いつも成り立つことを確かめる（テスト戦略 6.2）。
 */
public final class 性質 {

    private static final int 試行回数 = 1_000;

    private 性質() {
    }

    /** 失敗したら、同じ入力を作り直せる種を文に出す。 */
    public static void いつも成り立つ(Consumer<RandomGenerator> 検査) {
        long 最初の種 = new SplittableRandom().nextLong();
        for (int 回 = 0; 回 < 試行回数; 回++) {
            この種で成り立つ(最初の種 + 回, 検査);
        }
    }

    /** 失敗の文に出た種を渡して、同じ入力で確かめ直す。 */
    public static void この種で成り立つ(long 種, Consumer<RandomGenerator> 検査) {
        assertThatCode(() -> 検査.accept(new SplittableRandom(種)))
                .as("再現する種: %dL", 種)
                .doesNotThrowAnyException();
    }
}
