package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.監査操作;
import java.time.LocalDateTime;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** 絞り込んだ監査ログ。件数の上限に達したかを持つ（見えていない記録があるかもしれないため）。 */
class 監査ログの一覧Test {

    private static 監査記録 記録(int 番号) {
        return new 監査記録("staff", 監査操作.閲覧, 記録の結果.成功, new 記録の対象("顧客マスタ", "CT-" + 番号),
                LocalDateTime.of(2030, 4, 1, 10, 0), null);
    }

    @Test
    void 上限ちょうどは上限に達したとする() {
        var 一覧 = new 監査ログの一覧(IntStream.range(0, 監査ログの一覧.最大件数).mapToObj(監査ログの一覧Test::記録).toList());

        assertThat(一覧.記録()).hasSize(監査ログの一覧.最大件数);
        assertThat(一覧.上限に達した()).isTrue();
    }

    @Test
    void 上限に満たなければ上限に達していない() {
        var 一覧 = new 監査ログの一覧(IntStream.range(0, 監査ログの一覧.最大件数 - 1).mapToObj(監査ログの一覧Test::記録).toList());

        assertThat(一覧.上限に達した()).isFalse();
    }

    @Test
    void 上限を超えた分は含めない() {
        var 一覧 = new 監査ログの一覧(IntStream.range(0, 監査ログの一覧.最大件数 + 1).mapToObj(監査ログの一覧Test::記録).toList());

        assertThat(一覧.記録()).hasSize(監査ログの一覧.最大件数);
    }
}
