package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 不良の原因の区分。 */
@ValueObject
public enum 原因区分 {
    材料,
    段取と金型,
    加工,
    組付,
    仕上,
    その他;

    /** 画面で選んだ値から決める。 */
    public static 原因区分 選ぶ(String 値) {
        return Stream.of(values())
                .filter(区分 -> 区分.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("原因区分を選んでください"));
    }
}
