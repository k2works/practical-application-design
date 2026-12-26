package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 発注方式。方式によって、納期の決め方が決まっている。 */
@ValueObject
public enum 発注方式 {

    月次依頼(納期条件区分.納品指定日),
    週次発注(納期条件区分.発注日起算);

    private final 納期条件区分 決め方;

    発注方式(納期条件区分 決め方) {
        this.決め方 = 決め方;
    }

    void 納期条件を確かめる(納期条件 条件) {
        if (条件.区分() != 決め方) {
            throw new 業務ルール違反("%sの納期の決め方は、%sにしてください".formatted(name(), 決め方.name()));
        }
    }

    /** 画面で選んだ名前から決める。 */
    public static 発注方式 選ぶ(String 名前) {
        return Arrays.stream(values())
                .filter(方式 -> 方式.name().equals(名前))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("発注方式を選んでください"));
    }
}
