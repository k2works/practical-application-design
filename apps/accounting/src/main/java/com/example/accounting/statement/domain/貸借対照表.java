package com.example.accounting.statement.domain;

import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.shared.金額;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/** 貸借対照表。性質テストを先に書くための形だけで、中身は Bolt 31-2 で作る。 */
@ValueObject
public final class 貸借対照表 {

    private static final String 未実装 = "Bolt 31-2 で実装する";

    private 貸借対照表() {
    }

    public static 貸借対照表 作る(勘定科目の一覧 科目, 科目の増減の一覧 期首から期間末まで) {
        Objects.requireNonNull(科目);
        Objects.requireNonNull(期首から期間末まで);
        throw new UnsupportedOperationException(未実装);
    }

    public 金額 資産の合計() {
        throw new UnsupportedOperationException(未実装);
    }

    public 金額 負債と純資産の合計() {
        throw new UnsupportedOperationException(未実装);
    }

    public 金額 当期の利益() {
        throw new UnsupportedOperationException(未実装);
    }
}
