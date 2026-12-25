package com.example.accounting.period.application;

import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計年度の一覧;
import com.example.accounting.period.domain.会計年度リポジトリ;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.操作者;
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

    public 会計年度の作成(会計年度リポジトリ 年度の記録, 会計期間リポジトリ 期間の記録) {
        this.年度の記録 = 年度の記録;
        this.期間の記録 = 期間の記録;
    }

    @Transactional(readOnly = true)
    public 会計年度の一覧 年度の一覧を見る() {
        return 年度の記録.すべての年度();
    }

    @Transactional(readOnly = true)
    public 会計期間の一覧 期間の一覧を見る() {
        return 期間の記録.すべての期間();
    }

    /** 年度と 12 期間を、一緒に残す。 */
    @Transactional
    public 会計年度 作る(LocalDate 開始日, 操作者 操作者) {
        会計年度 年度 = 会計年度.始める(開始日);
        年度の記録.すべての年度().期間が重ならないことを確かめる(年度);
        年度の記録.新しい年度を残す(年度, 操作者);
        期間の記録.新しい期間を残す(年度.月ごとの期間(), 操作者);
        return 年度;
    }
}
