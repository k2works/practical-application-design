package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** 監査ログを絞り込む条件（US-26）。期間は必須で、366 日まで。そのほかの条件は任意。 */
class 監査の絞り込みTest {

    private static final LocalDate 開始 = LocalDate.of(2030, 4, 1);

    @Test
    void 期間は開始の日の0時から終了の日の翌日の0時の手前までになる() {
        監査の絞り込み 条件 = new 監査の絞り込み(開始, 開始.plusDays(2), null, null, null, null, false);

        assertThat(条件.以降()).isEqualTo(LocalDateTime.of(2030, 4, 1, 0, 0));
        assertThat(条件.より前()).isEqualTo(LocalDateTime.of(2030, 4, 4, 0, 0));
    }

    @Test
    void 開始と終了が同じ日なら1日だけ見る() {
        監査の絞り込み 条件 = new 監査の絞り込み(開始, 開始, null, null, null, null, false);

        assertThat(条件.より前()).isEqualTo(LocalDateTime.of(2030, 4, 2, 0, 0));
    }

    @Test
    void 期間の日付がなければ断る() {
        LocalDate なし = null;

        assertThatThrownBy(() -> new 監査の絞り込み(なし, 開始, null, null, null, null, false))
                .isInstanceOf(業務ルール違反.class).hasMessage("期間の開始と終了を指定してください");
        assertThatThrownBy(() -> new 監査の絞り込み(開始, なし, null, null, null, null, false))
                .isInstanceOf(業務ルール違反.class).hasMessage("期間の開始と終了を指定してください");
    }

    @Test
    void 開始が終了より後なら断る() {
        LocalDate 後の日 = 開始.plusDays(1);

        assertThatThrownBy(() -> new 監査の絞り込み(後の日, 開始, null, null, null, null, false))
                .isInstanceOf(業務ルール違反.class).hasMessage("期間の開始は終了以前にしてください");
    }

    @Test
    void 期間は366日まで() {
        assertThat(new 監査の絞り込み(開始, 開始.plusDays(365), null, null, null, null, false).日数()).isEqualTo(366);

        LocalDate 長すぎる終了 = 開始.plusDays(366);

        assertThatThrownBy(() -> new 監査の絞り込み(開始, 長すぎる終了, null, null, null, null, false))
                .isInstanceOf(業務ルール違反.class).hasMessage("期間は 366 日までにしてください");
    }

    @Test
    void 空欄の条件は指定なしとして扱う() {
        監査の絞り込み 条件 = new 監査の絞り込み(開始, 開始, " ", null, "", "  ", false);

        assertThat(条件.ログインID()).isEmpty();
        assertThat(条件.操作()).isEmpty();
        assertThat(条件.テーブル名()).isEmpty();
        assertThat(条件.レコードID()).isEmpty();
    }

    @Test
    void 監査ログを開いた記録は既定で除く() {
        assertThat(new 監査の絞り込み(開始, 開始, null, null, null, null, false).監査ログの閲覧を除く()).isTrue();
        assertThat(new 監査の絞り込み(開始, 開始, null, null, "顧客マスタ", null, false).監査ログの閲覧を除く()).isTrue();
    }

    @Test
    void 含めると指定したとき_または対象の表に監査ログを指定したときは除かない() {
        assertThat(new 監査の絞り込み(開始, 開始, null, null, null, null, true).監査ログの閲覧を除く()).isFalse();
        assertThat(new 監査の絞り込み(開始, 開始, null, null, "監査ログデータ", null, false).監査ログの閲覧を除く()).isFalse();
    }

    @Test
    void 指定した条件はそのまま取り出せる() {
        監査の絞り込み 条件 = new 監査の絞り込み(開始, 開始, "staff", 監査操作.閲覧, "顧客マスタ", "CT-1", false);

        assertThat(条件.ログインID()).contains("staff");
        assertThat(条件.操作()).contains(監査操作.閲覧);
        assertThat(条件.テーブル名()).contains("顧客マスタ");
        assertThat(条件.レコードID()).contains("CT-1");
    }
}
