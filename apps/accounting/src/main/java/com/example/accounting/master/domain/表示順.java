package com.example.accounting.master.domain;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 表示順。
 * 一覧と財務諸表の並び。
 */
@ValueObject
public record 表示順(int 値) {

    private static final int 最小 = 1;

    public 表示順 {
        if (値 < 最小) {
            throw new 業務ルール違反("表示順は 1 以上の整数で入力してください。");
        }
    }

    public static 表示順 コードと同じ(勘定科目コード コード) {
        return new 表示順(Integer.parseInt(コード.値()));
    }
}
