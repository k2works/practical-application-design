package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納期の決め方。 */
@ValueObject
public enum 納期条件区分 {

    納品指定日,
    発注日起算;

    /** 画面で選んだ名前から決める。 */
    public static 納期条件区分 選ぶ(String 名前) {
        return Arrays.stream(values())
                .filter(区分 -> 区分.name().equals(名前))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("納期の決め方を選んでください"));
    }
}
