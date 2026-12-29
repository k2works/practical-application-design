package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 資材の区分。 */
@ValueObject
public enum 資材区分 {
    材料,
    部品,
    資材;

    /** 画面で選んだ値から決める。 */
    public static 資材区分 選ぶ(String 値) {
        return Stream.of(values())
                .filter(区分 -> 区分.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("区分を選んでください"));
    }
}
