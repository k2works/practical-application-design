package com.example.accounting.statement.domain;

import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.shared.金額;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/** 損益計算書。性質テストを先に書くための形だけで、中身は Bolt 31-3 で作る。 */
@ValueObject
public final class 損益計算書 {

    private static final String 未実装 = "Bolt 31-3 で実装する";

    private 損益計算書() {
    }

    public static 損益計算書 作る(勘定科目の一覧 科目, 科目の増減の一覧 期首から期間末まで) {
        Objects.requireNonNull(科目);
        Objects.requireNonNull(期首から期間末まで);
        throw new UnsupportedOperationException(未実装);
    }

    public 金額 当期純利益() {
        throw new UnsupportedOperationException(未実装);
    }
}
