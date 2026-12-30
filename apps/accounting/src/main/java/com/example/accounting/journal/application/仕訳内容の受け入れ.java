package com.example.accounting.journal.application;

import java.time.LocalDate;
import java.util.Optional;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.会計期間ID;
import org.springframework.stereotype.Service;

/**
 * 仕訳内容の受け入れ。
 * 下書きに残せる内容かを、起票日の会計期間と明細の科目で確かめる。
 */
@Service
public class 仕訳内容の受け入れ {

    private final 会計期間リポジトリ 期間の記録;
    private final 仕訳に使う科目の照会 科目;

    public 仕訳内容の受け入れ(会計期間リポジトリ 期間の記録, 仕訳に使う科目の照会 科目) {
        this.期間の記録 = 期間の記録;
        this.科目 = 科目;
    }

    /**
     * 確かめた内容が属する期間を返す。
     * 下書きを残し終わるまで期間を押さえ、締めの申請と同時に進まないようにする。
     */
    public 会計期間ID 受け入れる(仕訳の内容 内容) {
        起票日 日付 = 内容.日付();
        会計期間ID 期間 = 日付.属する期間(期間の記録.日付を含む期間を押さえる(日付.値()));
        科目.今の科目で確認する().確かめる(内容);
        return 期間;
    }

    /**
     * 起票日が属する、記帳できる期間を返す。
     *
     * @throws com.example.accounting.journal.domain.起票日の誤り その日付に記帳できないとき
     */
    public 会計期間ID 記帳する期間(起票日 日付) {
        return 日付.属する期間(期間の記録.日付を含む期間(日付.値()));
    }
    /** 決算整理の入力を始めるときの起票日。対象の期間の末日になる（US-16）。 */
    public Optional<LocalDate> 決算整理の日付() {
        return 期間の記録.すべての期間().整理の対象().map(期間 -> 期間.範囲().終了日());
    }

}
