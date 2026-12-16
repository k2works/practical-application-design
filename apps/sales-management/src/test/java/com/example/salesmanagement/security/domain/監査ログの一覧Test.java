package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.監査操作;
import java.time.LocalDateTime;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** 絞り込んだ監査ログ。最大件数を超える記録があるかを持つ（見えていない記録があると、事実として言えるように）。 */
class 監査ログの一覧Test {

    private static 監査記録 記録(int 番号) {
        return new 監査記録("staff", 監査操作.閲覧, 記録の結果.成功, new 記録の対象("顧客マスタ", "CT-" + 番号),
                LocalDateTime.of(2030, 4, 1, 10, 0), null);
    }

    private static 監査ログの一覧 件数(int 件数) {
        return new 監査ログの一覧(IntStream.range(0, 件数).mapToObj(監査ログの一覧Test::記録).toList());
    }

    @Test
    void 上限ちょうどは超えていない_全部を見せる() {
        var 一覧 = 件数(監査ログの一覧.最大件数);

        assertThat(一覧.見せる記録().count()).isEqualTo(監査ログの一覧.最大件数);
        assertThat(一覧.上限を超えた()).isFalse();
    }

    @Test
    void 上限に満たなければ超えていない() {
        assertThat(件数(監査ログの一覧.最大件数 - 1).上限を超えた()).isFalse();
    }

    @Test
    void 上限を1件でも超えたら超えたとし_見せるのは上限まで() {
        var 一覧 = 件数(監査ログの一覧.最大件数 + 1);

        assertThat(一覧.上限を超えた()).isTrue();
        assertThat(一覧.見せる記録().count()).isEqualTo(監査ログの一覧.最大件数);
    }

    @Test
    void 問い合わせる件数は上限より1件多い() {
        assertThat(監査ログの一覧.問い合わせる件数 - 監査ログの一覧.最大件数).isEqualTo(1);
    }
}
