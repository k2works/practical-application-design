package com.example.accounting.ledger.application;

import com.example.accounting.ledger.domain.残高リポジトリ;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.period.domain.会計期間状態;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首からの残高の照会。
 * 財務諸表は会計期間を参照しないため、月の選択肢と締めの状態もここで答える。
 */
@Service
public class 期首からの残高の照会 {

    private final 会計期間リポジトリ 期間の記録;
    private final 残高リポジトリ 残高の記録;

    public 期首からの残高の照会(会計期間リポジトリ 期間の記録, 残高リポジトリ 残高の記録) {
        this.期間の記録 = 期間の記録;
        this.残高の記録 = 残高の記録;
    }

    /** 選べる月の末日。 */
    @Transactional(readOnly = true)
    public List<LocalDate> 選べる月の末日() {
        return 期間の記録.すべての期間().値().stream().map(月 -> 月.範囲().終了日()).toList();
    }

    /** 今日に近い月の末日。 */
    @Transactional(readOnly = true)
    public Optional<LocalDate> 初めに示す末日(LocalDate 今日) {
        return 期間の記録.すべての期間().近い期間(今日).map(月 -> 月.範囲().終了日());
    }

    /** 締めていない最初の月の末日。すべて締めていれば、今日に近い月の末日。 */
    @Transactional(readOnly = true)
    public Optional<LocalDate> 締めていない最初の月の末日(LocalDate 今日) {
        var 一覧 = 期間の記録.すべての期間();
        return 一覧.締めていない最初の期間().or(() -> 一覧.近い期間(今日)).map(月 -> 月.範囲().終了日());
    }

    /** 会計年度の最初の月から、指定した末日の月までの増減。年度の月初残高を含む。 */
    @Transactional(readOnly = true)
    public 期首からの残高 照会する(LocalDate 末日) {
        var 一覧 = 期間の記録.すべての期間();
        照会する期間 期間 = 照会する期間.期首から(一覧, 末日);
        会計期間 月 = 一覧.終わる期間(末日).orElseThrow(照会する期間::一覧にない);
        照会する期間 当月 = 照会する期間.選ぶ(一覧, 月.範囲().開始日(), 末日);
        return new 期首からの残高(期間.範囲().開始日(), 月.範囲().開始日(),
                残高の記録.期間より前の増減(期間).合わせる(残高の記録.期間の増減(期間)),
                残高の記録.期間の増減(当月), 月.状態() == 会計期間状態.締め済);
    }
}
