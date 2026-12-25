package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間リポジトリ;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 確定の検査。
 * 保存した後に、期間の締めや科目の変更があったかもしれないので、確定の直前に確かめ直す。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 確定の検査 {

    private final 会計期間リポジトリ 期間の記録;
    private final 仕訳に使う科目の照会 科目;

    public 確定の検査(会計期間リポジトリ 期間の記録, 仕訳に使う科目の照会 科目) {
        this.期間の記録 = 期間の記録;
        this.科目 = 科目;
    }

    /** 確定が終わるまで、この期間の締めとほかの確定を待たせる。 */
    public Optional<会計期間> 期間を押さえる(起票日 日付) {
        return 期間の記録.日付を含む期間を押さえる(日付.値());
    }

    public void 確かめる(仕訳の内容 内容, Optional<会計期間> 押さえた期間) {
        内容.日付().属する期間(押さえた期間);
        科目.今の科目で確認する().確かめる(内容);
    }
}
