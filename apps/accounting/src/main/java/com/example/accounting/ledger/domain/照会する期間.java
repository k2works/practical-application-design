package com.example.accounting.ledger.domain;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 照会する期間。
 * 1 つの会計年度の中の、続いた月の範囲。
 */
@ValueObject
public record 照会する期間(決算期 年度, 月度 最初, 月度 最後, 期間 範囲) {

    public LocalDate 開始日() {
        return 範囲.開始日();
    }

    public LocalDate 終了日() {
        return 範囲.終了日();
    }

    /** 月の初日と末日で選ぶ。 */
    public static 照会する期間 選ぶ(会計期間の一覧 一覧, LocalDate 開始日, LocalDate 終了日) {
        return つなぐ(
                一覧.始まる期間(開始日).orElseThrow(照会する期間::一覧にない),
                一覧.終わる期間(終了日).orElseThrow(照会する期間::一覧にない));
    }

    /** 会計年度の最初の月から、指定した末日の月まで。財務諸表は、この範囲の残高で作る。 */
    public static 照会する期間 期首から(会計期間の一覧 一覧, LocalDate 終了日) {
        会計期間 最後 = 一覧.終わる期間(終了日).orElseThrow(照会する期間::一覧にない);
        return つなぐ(一覧.年度の最初の期間(最後.番号().決算期()).orElseThrow(照会する期間::一覧にない), 最後);
    }

    /** 今日に近い 1 か月。 */
    public static Optional<照会する期間> 初めに示す(会計期間の一覧 一覧, LocalDate 今日) {
        return 一覧.近い期間(今日).map(月 -> つなぐ(月, 月));
    }

    public static 業務ルール違反 一覧にない() {
        return new 業務ルール違反("期間は、一覧の月から選んでください。");
    }

    private static 照会する期間 つなぐ(会計期間 最初, 会計期間 最後) {
        if (最後.範囲().終了日().isBefore(最初.範囲().開始日())) {
            throw new 業務ルール違反("終わりの月は、始まりの月以降にしてください。");
        }
        if (!最初.番号().決算期().equals(最後.番号().決算期())) {
            throw new 業務ルール違反("期間は、1 つの会計年度の中で選んでください。");
        }
        return new 照会する期間(最初.番号().決算期(), 最初.番号().月度(), 最後.番号().月度(),
                new 期間(最初.範囲().開始日(), 最後.範囲().終了日()));
    }
}
