package com.example.accounting.journal.domain;

import com.example.accounting.period.domain.期間;
import org.jmolecules.ddd.annotation.Repository;

/** 締めの承認の前に確かめる仕訳を読む。 */
@Repository
@FunctionalInterface
public interface 要確認の仕訳の参照 {

    /** 訂正は赤伝の起票日、決算整理はその仕訳の起票日が、期間に入るもの。 */
    要確認の仕訳の一覧 要確認の仕訳(期間 起票日の範囲);
}
