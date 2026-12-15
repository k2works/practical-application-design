package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 価格を追加するときの規則（US-02）。重なりと過去の日付は登録できない。 */
class 販売条件の履歴Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final LocalDate 三十日後 = 今日.plusDays(30);

    @Test
    void 追加すると前の価格が前日で閉じて適用日で単価が切り替わる() {
        販売条件の履歴 履歴 = 千二百円を今日から().追加(条件(販路.直営小売, 1300, 三十日後), 今日);

        assertThat(履歴.有効な単価(販路.直営小売, 三十日後.minusDays(1))).contains(単価(1200));
        assertThat(履歴.有効な単価(販路.直営小売, 三十日後)).contains(単価(1300));
        assertThat(履歴.有効な単価(販路.直営小売, 三十日後.plusYears(1))).contains(単価(1300));
    }

    @Test
    void 閉じた期間の外は価格が無い() {
        販売条件の履歴 履歴 = 千二百円を今日から().追加(条件(販路.直営小売, 1300, 三十日後), 今日);

        assertThat(履歴.有効な単価(販路.直営小売, 今日.minusDays(1))).isEmpty();
    }

    @Test
    void すでにある期間の中から始まる価格は重なるので拒否する() {
        販売条件の履歴 履歴 = 千二百円を今日から().追加(条件(販路.直営小売, 1300, 三十日後), 今日);

        販路別販売条件 拒否される条件 = 条件(販路.直営小売, 1100, 今日.plusDays(15));

        assertThatThrownBy(() -> 追加した結果(履歴, 拒否される条件))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("重なり");
    }

    @Test
    void 開始日が同じ価格は拒否する() {
        販売条件の履歴 履歴 = 千二百円を今日から();

        販路別販売条件 拒否される条件 = 条件(販路.直営小売, 1100, 今日);

        assertThatThrownBy(() -> 追加した結果(履歴, 拒否される条件))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("重なり");
    }

    @Test
    void 今日より前の日付は拒否する() {
        販売条件の履歴 履歴 = 千二百円を今日から();

        販路別販売条件 拒否される条件 = 条件(販路.直営小売, 1100, 今日.minusDays(1));

        assertThatThrownBy(() -> 追加した結果(履歴, 拒否される条件))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("過去");
    }

    @Test
    void 終了日のない後の価格より前から始まる価格は重なるので拒否する() {
        販売条件の履歴 履歴 = 千二百円を今日から().追加(条件(販路.直営小売, 1300, 三十日後), 今日);

        販路別販売条件 拒否される条件 = 条件(販路.直営小売, 1100, 三十日後.minusDays(1));

        assertThatThrownBy(() -> 追加した結果(履歴, 拒否される条件))
                .isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 別の販路の価格は影響しない() {
        販売条件の履歴 履歴 = 千二百円を今日から().追加(条件(販路.EC, 1500, 今日), 今日);

        assertThat(履歴.有効な単価(販路.直営小売, 今日)).contains(単価(1200));
        assertThat(履歴.有効な単価(販路.EC, 今日)).contains(単価(1500));
    }

    private static 販売条件の履歴 追加した結果(販売条件の履歴 履歴, 販路別販売条件 条件) {
        return 履歴.追加(条件, 今日);
    }

    private static 販売条件の履歴 千二百円を今日から() {
        return new 販売条件の履歴(条件(販路.直営小売, 1200, 今日));
    }

    private static 販路別販売条件 条件(販路 販路, int 円, LocalDate 開始日) {
        return new 販路別販売条件(販路, 単価(円), 開始日);
    }

    private static 単価 単価(int 円) {
        return new 単価(new 金額(円));
    }
}
