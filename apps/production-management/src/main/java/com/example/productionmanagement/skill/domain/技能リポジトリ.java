package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 技能マップと作業標準のリポジトリ。 */
@Repository
public interface 技能リポジトリ {

    技能マップ 技能マップ();

    /** 同じ名前があれば、登録せずに false を返す。 */
    boolean 登録する(String 名称);

    void 記録する(習熟 記録);

    作業標準一覧 作業標準(技能番号 番号);

    /** 同じ版がすでにあれば、足さずに false を返す。 */
    boolean 足す(作業標準 標準);
}
