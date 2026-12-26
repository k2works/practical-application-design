package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納期の決め方と、発注日起算のときの日数。納品指定日では、日数を null にする。 */
@ValueObject
public record 納期条件(納期条件区分 区分, 日数 納期日数) {

    public 納期条件 {
        if (区分 == 納期条件区分.発注日起算 && 納期日数 == null) {
            throw new 業務ルール違反("納期日数を入力してください");
        }
        if (区分 == 納期条件区分.納品指定日 && 納期日数 != null) {
            throw new 業務ルール違反("納期日数は、納期の決め方が発注日起算のときだけ入力してください");
        }
    }

    public String 説明() {
        return 納期日数 == null ? 区分.name() : "発注日から %d 日".formatted(納期日数.値());
    }
}
