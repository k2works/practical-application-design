package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 技能と、担当者ごとの習熟。 */
@ValueObject
public record 技能マップ(技能一覧 技能, 習熟一覧 全員の習熟) {

    public 習熟一覧 習熟(技能番号 番号) {
        return new 習熟一覧(全員の習熟.値().stream().filter(習熟 -> 習熟.技能().equals(番号)).toList());
    }

    public long 単独以上の人数(技能番号 番号) {
        return 習熟(番号).単独以上の人数();
    }
}
