package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 構成に入れる商品の集まり。空では作れない。ギフトセットの温度帯は、ここから決まる（US-05）。
 */
@ValueObject
public record 構成の候補(List<構成の選択> 選択) {

    public 構成の候補 {
        選択 = List.copyOf(選択);
        if (選択.isEmpty()) {
            throw new 業務ルール違反("構成商品を 1 つ以上選んでください");
        }
    }

    /** 構成商品のうち、最も厳しい温度帯。 */
    public 温度帯 温度帯を決める() {
        return 選択.stream()
                .map(構成の選択::温度帯)
                .reduce(温度帯::厳しい方)
                .orElseThrow();
    }

    public ギフトセット構成 構成(int 版) {
        return new ギフトセット構成(版, new 構成明細の一覧(選択.stream()
                .map(項目 -> new 構成明細(項目.商品コード(), 項目.数量()))
                .toList()));
    }
}
