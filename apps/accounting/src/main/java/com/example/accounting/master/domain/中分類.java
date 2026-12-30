package com.example.accounting.master.domain;

import com.example.accounting.shared.勘定科目コード;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 中分類。
 * 貸借対照表の流動と固定の区分。勘定科目コードの先頭の 2 桁が表す。
 */
@ValueObject
public enum 中分類 {
    流動資産("11", 取引要素区分.資産),
    固定資産("12", 取引要素区分.資産),
    流動負債("21", 取引要素区分.負債),
    固定負債("22", 取引要素区分.負債);

    private final String 番号;
    private final 取引要素区分 要素;

    中分類(String 番号, 取引要素区分 要素) {
        this.番号 = 番号;
        this.要素 = 要素;
    }

    public 取引要素区分 取引要素() {
        return 要素;
    }

    public static Optional<中分類> コードから求める(勘定科目コード コード) {
        return Stream.of(values()).filter(分類 -> コード.値().startsWith(分類.番号)).findFirst();
    }

    public 勘定科目コード 見出しのコード() {
        return new 勘定科目コード(番号 + "000");
    }
}
