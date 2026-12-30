package com.example.productionmanagement.skill.datasource;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.skill.domain.作業標準;
import com.example.productionmanagement.skill.domain.作業標準一覧;
import com.example.productionmanagement.skill.domain.技能;
import com.example.productionmanagement.skill.domain.技能マップ;
import com.example.productionmanagement.skill.domain.技能リポジトリ;
import com.example.productionmanagement.skill.domain.技能レベル;
import com.example.productionmanagement.skill.domain.技能一覧;
import com.example.productionmanagement.skill.domain.習熟一覧;
import com.example.productionmanagement.skill.domain.技能番号;
import com.example.productionmanagement.skill.domain.習熟;
import org.springframework.stereotype.Repository;

/** 技能マップと作業標準のデータソース。 */
@Repository
public class 技能データソース implements 技能リポジトリ {

    private final 技能Mapper mapper;
    private final 操作者の提供 操作者;

    public 技能データソース(技能Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 技能マップ 技能マップ() {
        return new 技能マップ(
                new 技能一覧(mapper.技能().stream().map(行 -> new 技能(new 技能番号(行.番号()), 行.名称())).toList()),
                new 習熟一覧(mapper.習熟().stream()
                        .map(行 -> new 習熟(new 技能番号(行.技能()), new 担当者コード(行.担当()), 技能レベル.選ぶ(行.レベル())))
                        .toList()));
    }

    @Override
    public boolean 登録する(String 名称) {
        return mapper.技能を足す(名称, 操作者.ログインID()) == 1;
    }

    @Override
    public void 記録する(習熟 記録) {
        mapper.習熟を書く(new 習熟の行(記録.技能().値(), 記録.担当().値(), 記録.レベル().name()), 操作者.ログインID());
    }

    @Override
    public 作業標準一覧 作業標準(技能番号 番号) {
        return new 作業標準一覧(mapper.作業標準(番号.値()));
    }

    @Override
    public boolean 足す(作業標準 標準) {
        return mapper.作業標準を足す(標準, 操作者.ログインID()) == 1;
    }
}
