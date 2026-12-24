package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.HashSet;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 使う原料の並び。同じ原料は 1 回だけ書ける。0 件でもよい。
 */
@ValueObject
public record 原料の使用の一覧(List<原料の使用> 使用) {

    public 原料の使用の一覧 {
        使用 = List.copyOf(使用);
        if (new HashSet<>(使用.stream().map(原料の使用::原料).toList()).size() != 使用.size()) {
            throw new 業務ルール違反("同じ原料が重複しています。まとめて 1 行にしてください");
        }
    }
}
