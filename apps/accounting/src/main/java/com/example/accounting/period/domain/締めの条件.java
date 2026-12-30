package com.example.accounting.period.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 締めの条件。
 * 締めを申請する前に満たすこと。残っている下書きの件数と、前の期間の状態。
 */
@ValueObject
public record 締めの条件(int 未確定の件数, Optional<会計期間状態> 前の期間の状態) {

    public boolean 満たす() {
        return 満たさない理由().findAny().isEmpty();
    }

    public Stream<String> 満たさない理由() {
        List<String> 理由 = new ArrayList<>();
        if (未確定の件数 > 0) {
            理由.add("未確定の仕訳が %d 件あります。".formatted(未確定の件数));
        }
        if (前の期間の状態.filter(状態 -> !状態.締め終えた()).isPresent()) {
            理由.add("前の期間が締め済ではありません。");
        }
        return 理由.stream();
    }
}
