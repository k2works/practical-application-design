package com.example.accounting.closing.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.要確認の仕訳の参照;
import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計年度リポジトリ;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.period.domain.締めの条件;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.決算期;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 月次締めの画面に出す、期間の状態と締めの条件を読む。 */
@Service
@Transactional(readOnly = true)
public class 締めの照会 {

    private final 会計年度リポジトリ 年度の記録;
    private final 会計期間リポジトリ 期間の記録;
    private final 下書きリポジトリ 下書きの記録;
    private final 要確認の仕訳の参照 仕訳の参照;

    public 締めの照会(会計年度リポジトリ 年度の記録, 会計期間リポジトリ 期間の記録, 下書きリポジトリ 下書きの記録,
            要確認の仕訳の参照 仕訳の参照) {
        this.年度の記録 = 年度の記録;
        this.期間の記録 = 期間の記録;
        this.下書きの記録 = 下書きの記録;
        this.仕訳の参照 = 仕訳の参照;
    }

    public List<締めの対象> 期間の一覧() {
        Map<決算期, String> 名称 = 年度の名称();
        return 期間の記録.すべての期間().値().stream()
                .map(期間 -> new 締めの対象(名称.get(期間.番号().決算期()), 期間)).toList();
    }

    /** 期間を指定しなければ、締めていない最初の期間。 */
    public Optional<会計期間ID> 初めに示す期間() {
        return 期間の記録.すべての期間().値().stream()
                .filter(期間 -> !期間.状態().締め終えた()).map(会計期間::番号).findFirst();
    }

    public Optional<締めの詳細> 詳細(会計期間ID 番号) {
        会計期間の一覧 一覧 = 期間の記録.すべての期間();
        return 一覧.番号の期間(番号).map(対象 -> new 締めの詳細(new 締めの対象(年度の名称().get(番号.決算期()), 対象),
                条件(対象, 一覧, 下書きの記録), 期間の記録.最後の締めの操作(番号),
                期間の記録.最後の締めの操作の番号(番号),
                仕訳の参照.要確認の仕訳(対象.範囲()).値(), 期間の記録.締めの操作の履歴(番号).値()));
    }

    static 締めの条件 条件(会計期間 対象, 会計期間の一覧 一覧, 下書きリポジトリ 下書きの記録) {
        return new 締めの条件(下書きの記録.下書きの件数(対象.範囲()), 一覧.前の期間(対象).map(会計期間::状態),
                一覧.前の年度がある(対象));
    }

    private Map<決算期, String> 年度の名称() {
        return 年度の記録.すべての年度().値().stream()
                .collect(Collectors.toMap(会計年度::番号, 会計年度::名称));
    }
}
