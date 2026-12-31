package com.example.accounting.closing.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.期首残高リポジトリ;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.締めの条件;
import org.springframework.stereotype.Service;

/** 期間の締めの条件を、下書き、前の期間、期首残高の有無から読む。画面の表示と、申請・承認で同じ条件を使う。 */
@Service
public class 締めの条件の照会 {

    private final 下書きリポジトリ 下書きの記録;
    private final 期首残高リポジトリ 期首の記録;

    public 締めの条件の照会(下書きリポジトリ 下書きの記録, 期首残高リポジトリ 期首の記録) {
        this.下書きの記録 = 下書きの記録;
        this.期首の記録 = 期首の記録;
    }

    public 締めの条件 条件(会計期間 対象, 会計期間の一覧 一覧) {
        boolean 最初の月 = 一覧.前の期間(対象).isEmpty();
        return new 締めの条件(下書きの記録.下書きの件数(対象.範囲()), 一覧.前の期間(対象).map(会計期間::状態),
                一覧.前の年度がある(対象), 最初の月 && 期首の記録.有効な仕訳().isEmpty());
    }
}
