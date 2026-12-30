package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 担当者が、その技能をどこまでできるか。 */
@ValueObject
public enum 技能レベル {
    未経験,
    指導付き,
    単独,
    指導可;

    /** 画面で選んだ値から決める。 */
    public static 技能レベル 選ぶ(String 値) {
        return Stream.of(values())
                .filter(レベル -> レベル.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("レベルを選んでください"));
    }

    public boolean 単独以上() {
        return this == 単独 || this == 指導可;
    }
}
