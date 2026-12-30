package com.example.productionmanagement.diemaking.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.金型コード;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Objects;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class 金型案件Test {

    private static final LocalDate 受領日 = LocalDate.of(2039, 4, 1);
    private static final LocalDate 今日 = 受領日.plusDays(40);
    private static final 担当者コード 担当 = new 担当者コード("WK-1");

    private final 金型案件 受付 = 金型案件.受け付ける(new 案件番号("DC-203904-0001"), new 案件の内容(
            new 顧客コード("C-1"), "灰皿", "DZ-1", new 案件の納期(受領日, 受領日.plusDays(60))));

    @Tag("US-47-AC1")
    @Test
    void 設計の実績で製作中になり_仕上の実績で試作確認中になる() {
        金型案件 設計済 = 設計中().実績を記録する(案件の工程.設計, 受領日.plusDays(3), 担当, 今日);
        assertThat(設計済.状態()).isEqualTo(案件の状態.製作中);
        assertThat(試作確認中().状態()).isEqualTo(案件の状態.試作確認中);
    }

    @Tag("US-47-AC1")
    @Test
    void 前の工程が終わっていない実績と_受領日より前の実績は断る() {
        assertThatThrownBy(() -> Objects.requireNonNull(
                設計中().実績を記録する(案件の工程.組立, 受領日.plusDays(3), 担当, 今日)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("前の工程");
        assertThatThrownBy(() -> Objects.requireNonNull(
                設計中().実績を記録する(案件の工程.設計, 受領日.minusDays(1), 担当, 今日)))
                .isInstanceOf(業務ルール違反.class);
    }

    @Tag("US-47-AC2")
    @Test
    void 予定日を過ぎて終わっていない工程があれば_遅れになる() {
        金型案件 案件 = 設計中().予定を立てる(案件の工程.設計, 受領日.plusDays(5), 担当);

        assertThat(案件.遅れ(受領日.plusDays(5))).isFalse();
        assertThat(案件.遅れ(受領日.plusDays(6))).isTrue();
    }

    @Tag("US-49-AC1")
    @Test
    void 不承認なら設計からやり直し_予定日は立て直し_担当は残る() {
        金型案件 やり直し = 試作確認中().試作を確認する(false, 受領日.plusDays(30), 今日);

        assertThat(やり直し.状態()).isEqualTo(案件の状態.設計中);
        assertThat(やり直し.日程().値()).noneMatch(工程の日程::終わった);
        assertThat(やり直し.日程().探す(案件の工程.設計).担当()).isEqualTo(担当);
    }

    @Tag("US-49-AC2")
    @Test
    void 承認の後に金型を登録して量産へ移ると完了し_製作期間が分かる() {
        金型案件 承認 = 試作確認中().試作を確認する(true, 受領日.plusDays(30), 今日);
        assertThatThrownBy(() -> Objects.requireNonNull(
                承認.量産へ移行する(new 製品コード("PROD-1")))).isInstanceOf(業務ルール違反.class);

        金型案件 完了 = 承認.金型を登録する(new 金型コード("DIE-0001")).量産へ移行する(new 製品コード("PROD-1"));

        assertThat(完了.状態()).isEqualTo(案件の状態.完了);
        assertThat(完了.製作期間()).isEqualTo(30L);
    }

    @Test
    void 未来の日と_前の工程より前の日の実績は断り_直前の実績は取り消せる() {
        金型案件 設計済 = 設計中().実績を記録する(案件の工程.設計, 受領日.plusDays(10), 担当, 今日);

        assertThatThrownBy(() -> Objects.requireNonNull(
                設計済.実績を記録する(案件の工程.部品加工, 今日.plusDays(1), 担当, 今日)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("今日より後");
        assertThatThrownBy(() -> Objects.requireNonNull(
                設計済.実績を記録する(案件の工程.部品加工, 受領日.plusDays(9), 担当, 今日)))
                .isInstanceOf(業務ルール違反.class);
        assertThat(設計済.実績を取り消す(案件の工程.設計).状態()).isEqualTo(案件の状態.設計中);
        assertThatThrownBy(() -> Objects.requireNonNull(試作確認中().実績を取り消す(案件の工程.組立)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("後の工程");
    }

    private 金型案件 設計中() {
        return 受付.仕様確認を始める().仕様を確定する();
    }

    private 金型案件 試作確認中() {
        return 設計中()
                .実績を記録する(案件の工程.設計, 受領日.plusDays(3), 担当, 今日)
                .実績を記録する(案件の工程.部品加工, 受領日.plusDays(10), 担当, 今日)
                .実績を記録する(案件の工程.組立, 受領日.plusDays(15), 担当, 今日)
                .実績を記録する(案件の工程.仕上, 受領日.plusDays(20), 担当, 今日);
    }
}
