package com.example.accounting.period.application;

import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計年度の一覧;
import com.example.accounting.period.domain.会計年度リポジトリ;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 会計年度の作成。
 */
@Service
public class 会計年度の作成 {

    private final 会計年度リポジトリ 年度の記録;
    private final 会計期間リポジトリ 期間の記録;
    private final 監査ログ 監査;

    public 会計年度の作成(会計年度リポジトリ 年度の記録, 会計期間リポジトリ 期間の記録, 監査ログ 監査) {
        this.年度の記録 = 年度の記録;
        this.期間の記録 = 期間の記録;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 会計年度の一覧 年度の一覧を見る() {
        return 年度の記録.すべての年度();
    }

    @Transactional(readOnly = true)
    public 会計期間の一覧 期間の一覧を見る() {
        return 期間の記録.すべての期間();
    }

    /** 年度と 12 期間を一緒に残し、監査にも残す。 */
    @Transactional
    public 会計年度 作る(LocalDate 開始日, 操作者 操作者) {
        会計年度 年度 = 会計年度.始める(開始日);
        会計年度の一覧 これまでの年度 = 年度の記録.すべての年度();
        これまでの年度.期間が重ならないことを確かめる(年度);
        これまでの年度.前の年度に続くことを確かめる(年度);
        年度の記録.新しい年度を残す(年度, 操作者);
        期間の記録.新しい期間を残す(年度.月ごとの期間(), 操作者);
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.登録,
                new 監査の対象("会計年度マスタ", String.valueOf(年度.番号().値()))));
        return 年度;
    }
}
