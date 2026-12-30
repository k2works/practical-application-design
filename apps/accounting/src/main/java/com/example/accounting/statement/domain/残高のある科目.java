package com.example.accounting.statement.domain;

import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 勘定科目と、通常の側を正にした残高。 */
@ValueObject
record 残高のある科目(勘定科目コード コード, 勘定科目名 名称, 金額 金額) {

    static 残高のある科目 作る(勘定科目 科目, 科目の増減の一覧 増減) {
        return new 残高のある科目(科目.コード(), 科目.名称(), 増減.科目で探す(科目.コード()).差し引き(科目.分類().要素().貸借区分()));
    }

    財務諸表の行 行にする() {
        return new 財務諸表の行(名称.値(), 金額, true, Optional.of(コード));
    }
}
