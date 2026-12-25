package com.example.accounting.master.domain;

import com.example.accounting.shared.勘定科目コード;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 勘定科目の一覧。
 * 表示順に並ぶ。
 */
@ValueObject
public record 勘定科目の一覧(List<勘定科目> 値) {

    public 勘定科目の一覧 {
        値 = List.copyOf(値);
    }

    public 勘定科目の一覧 仕訳に使える科目() {
        return new 勘定科目の一覧(値.stream().filter(勘定科目::仕訳に使える).toList());
    }

    public Optional<勘定科目> 探す(勘定科目コード コード) {
        return 値.stream().filter(科目 -> 科目.コード().equals(コード)).findFirst();
    }
}
