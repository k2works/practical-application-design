package com.example.accounting.period.domain;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import java.time.LocalDate;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 会計年度。
 * 決算の単位となる 1 年。月ごとの会計期間を作る。
 */
@AggregateRoot
public record 会計年度(@Identity 決算期 番号, 期間 範囲, 会計年度状態 状態) {

    /** 月の初日だけを開始日にできる。 */
    public static 会計年度 始める(LocalDate 開始日) {
        if (!開始日.equals(開始日.withDayOfMonth(1))) {
            throw new 業務ルール違反("開始日は、月の初日（1 日）にしてください。");
        }
        return new 会計年度(
                決算期.開始日から求める(開始日),
                期間.月数で作る(開始日, 月度.一年の月数), 会計年度状態.稼働中);
    }

    public 会計期間の一覧 月ごとの期間() {
        return new 会計期間の一覧(IntStream.rangeClosed(1, 月度.一年の月数).mapToObj(this::期間を作る).toList());
    }

    /** 終わりの月で呼ぶ。2028-03-31 に終わる年度は「2028 年 3 月期」。 */
    public String 名称() {
        return "%d 年 %d 月期".formatted(範囲.終了日().getYear(), 範囲.終了日().getMonthValue());
    }

    private 会計期間 期間を作る(int 月) {
        return new 会計期間(
                new 会計期間ID(番号, new 月度(月)),
                期間.月数で作る(範囲.開始日().plusMonths(月 - 1L), 1), 会計期間状態.記帳可);
    }
}
