package com.example.productionmanagement.skill.datasource;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.skill.domain.OJTリポジトリ;
import com.example.productionmanagement.skill.domain.OJT実績;
import com.example.productionmanagement.skill.domain.OJT実績一覧;
import com.example.productionmanagement.skill.domain.OJT番号;
import com.example.productionmanagement.skill.domain.OJT計画;
import com.example.productionmanagement.skill.domain.OJT計画一覧;
import com.example.productionmanagement.skill.domain.受け持ち工程;
import com.example.productionmanagement.skill.domain.受け持ち工程一覧;
import com.example.productionmanagement.skill.domain.実施の内容;
import com.example.productionmanagement.skill.domain.技能レベル;
import com.example.productionmanagement.skill.domain.技能番号;
import com.example.productionmanagement.skill.domain.指導の組;
import com.example.productionmanagement.skill.domain.新しいOJT実績;
import com.example.productionmanagement.skill.domain.新しいOJT計画;
import com.example.productionmanagement.skill.domain.育成の期間;
import com.example.productionmanagement.skill.domain.育成の目標;
import org.springframework.stereotype.Repository;

/** OJT のデータソース。 */
@Repository
public class OJTデータソース implements OJTリポジトリ {

    private final OJTMapper mapper;
    private final 操作者の提供 操作者;

    public OJTデータソース(OJTMapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public OJT計画一覧 計画() {
        return new OJT計画一覧(mapper.計画().stream()
                .map(行 -> new OJT計画(new OJT番号(行.番号()),
                        new 指導の組(new 担当者コード(行.担当()), new 担当者コード(行.指導者())),
                        new 育成の目標(new 技能番号(行.技能()), 技能レベル.選ぶ(行.レベル())),
                        new 育成の期間(行.開始(), 行.終了())))
                .toList());
    }

    @Override
    public void 作る(新しいOJT計画 計画) {
        mapper.計画を足す(new 計画の行(0, 計画.組().担当().値(), 計画.組().指導者().値(), 計画.目標().技能().値(),
                        計画.目標().レベル().name(), 計画.期間().開始(), 計画.期間().終了()),
                計画.要求().値().toString(), 操作者.ログインID());
    }

    @Override
    public void 計画を取り消す(OJT番号 番号) {
        mapper.計画を取り消す(番号.値(), 操作者.ログインID());
    }

    @Override
    public OJT実績一覧 実績(OJT番号 番号) {
        return new OJT実績一覧(mapper.実績(番号.値()).stream()
                .map(行 -> new OJT実績(行.番号(), new 実施の内容(行.実施日(), 行.内容()), new 受け持ち工程(行.工程())))
                .toList());
    }

    @Override
    public 受け持ち工程一覧 受け持ち工程(担当者コード 担当) {
        return new 受け持ち工程一覧(mapper.受け持ち工程(担当.値()).stream().map(受け持ち工程::new).toList());
    }

    @Override
    public void 記録する(新しいOJT実績 実績) {
        mapper.実績を足す(実績, 実績.要求().値().toString(), 操作者.ログインID());
    }

    @Override
    public void 実績を取り消す(OJT番号 番号, int 実績番号) {
        mapper.実績を取り消す(番号.値(), 実績番号, 操作者.ログインID());
    }
}
