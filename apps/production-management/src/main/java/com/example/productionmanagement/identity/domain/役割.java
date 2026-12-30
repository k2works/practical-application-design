package com.example.productionmanagement.identity.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者の役割。兼務できる。 */
@ValueObject
public enum 役割 {
    営業,
    生産管理課,
    製造課,
    品質管理課,
    資材課,
    設計課,
    金型製作課,
    社長,
    管理者;

    /** 画面で選んだ値から決める。 */
    public static 役割 選ぶ(String 値) {
        return Stream.of(values())
                .filter(役割 -> 役割.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("役割を選んでください"));
    }
}
