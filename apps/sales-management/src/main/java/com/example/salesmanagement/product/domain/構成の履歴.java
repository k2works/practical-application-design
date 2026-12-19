package com.example.salesmanagement.product.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ギフトセットの構成の版の集まり。新しい版から順に持つ。
 */
@ValueObject
public record 構成の履歴(List<ギフトセット構成> 版の一覧) {

    public static final String 競合の理由 = "ほかの人が構成を変えました。内容を確かめて、もう一度登録してください";

    public 構成の履歴 {
        版の一覧 = List.copyOf(版の一覧.stream()
                .sorted(Comparator.comparingInt(ギフトセット構成::版).reversed())
                .toList());
    }

    public Optional<ギフトセット構成> 今の構成() {
        return 版の一覧.stream().findFirst();
    }
}
