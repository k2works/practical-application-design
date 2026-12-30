package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.担当者一覧;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 技能と、担当者ごとの習熟。 */
@ValueObject
public record 技能マップ(技能一覧 技能, 習熟一覧 全員の習熟) {

    /** 退職や異動で止めた人は、数えない。 */
    public 技能マップ 在籍者に絞る(担当者一覧 在籍者) {
        List<担当者コード> コード = 在籍者.値().stream().map(担当者::コード).toList();
        return new 技能マップ(技能, new 習熟一覧(全員の習熟.値().stream().filter(習熟 -> コード.contains(習熟.担当())).toList()));
    }

    public 習熟一覧 習熟(技能番号 番号) {
        return new 習熟一覧(全員の習熟.値().stream().filter(習熟 -> 習熟.技能().equals(番号)).toList());
    }

    public long 単独以上の人数(技能番号 番号) {
        return 習熟(番号).単独以上の人数();
    }
}
