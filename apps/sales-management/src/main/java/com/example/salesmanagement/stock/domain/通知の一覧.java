package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期限の通知の一覧（新しい順）。
 */
@ValueObject
public record 通知の一覧(List<通知の行> 行) {

    public 通知の一覧 {
        行 = List.copyOf(行);
    }

    public long 未読の件数() {
        return 行.stream().filter(通知 -> !通知.既読()).count();
    }
}
