package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 販売反応を見たあとの判断の区分（US-29）。 */
@ValueObject
public enum 判断の区分 {
    継続, 改良, 終了;

    public static 判断の区分 名称から(String 名称) {
        return Arrays.stream(values())
                .filter(区分 -> 区分.name().equals(名称))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("判断は、継続・改良・終了から選んでください"));
    }
}
