package com.example.accounting.ledger.domain;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試算表の行。
 * 1 つの科目の残高と増減。残高は、その科目の通常の側にあるときに正になる。
 */
@ValueObject
public record 試算表の行(
        勘定科目コード コード, 勘定科目名 名称, 貸借区分 残高の側, 金額 開始残高, 科目の増減 期間中) {

    static 試算表の行 作る(勘定科目 科目, 科目の増減 期間より前, 科目の増減 期間中) {
        貸借区分 通常の側 = 科目.分類().要素().貸借区分();
        return new 試算表の行(科目.コード(), 科目.名称(), 通常の側, 期間より前.差し引き(通常の側), 期間中);
    }

    public 金額 終了残高() {
        return 開始残高.足す(期間中.差し引き(残高の側));
    }

    boolean 示すものがある() {
        return !開始残高.ゼロである() || !期間中.動きがない();
    }
}
