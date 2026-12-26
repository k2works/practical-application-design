package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客区分。区分によって、発注方式が決まっている。 */
@ValueObject
public enum 顧客区分 {

    卸売企業(発注方式.月次依頼),
    X社PB(発注方式.週次発注);

    private final 発注方式 方式;

    顧客区分(発注方式 方式) {
        this.方式 = 方式;
    }

    void 発注方式を確かめる(発注方式 選んだ方式) {
        if (選んだ方式 != 方式) {
            throw new 業務ルール違反("%sの発注方式は、%sにしてください".formatted(name(), 方式.name()));
        }
    }

    /** 画面で選んだ名前から決める。 */
    public static 顧客区分 選ぶ(String 名前) {
        return Arrays.stream(values())
                .filter(区分 -> 区分.name().equals(名前))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("顧客区分を選んでください"));
    }
}
