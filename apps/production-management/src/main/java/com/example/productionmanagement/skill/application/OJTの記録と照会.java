package com.example.productionmanagement.skill.application;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.skill.domain.OJTリポジトリ;
import com.example.productionmanagement.skill.domain.OJT実績一覧;
import com.example.productionmanagement.skill.domain.OJT番号;
import com.example.productionmanagement.skill.domain.OJT計画;
import com.example.productionmanagement.skill.domain.OJT計画一覧;
import com.example.productionmanagement.skill.domain.受け持ち工程一覧;
import com.example.productionmanagement.skill.domain.新しいOJT実績;
import com.example.productionmanagement.skill.domain.新しいOJT計画;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** OJT の計画と実績を記録し、見る（US-52）。 */
@Service
public class OJTの記録と照会 {

    private final OJTリポジトリ 保管庫;
    private final Clock 時計;
    private final 技能の記録と照会 技能の照会;

    public OJTの記録と照会(OJTリポジトリ 保管庫, Clock 時計, 技能の記録と照会 技能の照会) {
        this.保管庫 = 保管庫;
        this.時計 = 時計;
        this.技能の照会 = 技能の照会;
    }

    @Transactional(readOnly = true)
    public OJT計画一覧 計画() {
        return 保管庫.計画();
    }

    @Transactional(readOnly = true)
    public OJT実績一覧 実績(OJT番号 番号) {
        return 保管庫.実績(番号);
    }

    @Transactional(readOnly = true)
    public 受け持ち工程一覧 受け持ち工程(担当者コード 担当) {
        return 保管庫.受け持ち工程(担当);
    }

    @Transactional
    public void 計画を作る(新しいOJT計画 計画) {
        技能の照会.技能を確かめる(計画.目標().技能());
        技能の照会.担当者を確かめる(計画.組().担当());
        技能の照会.担当者を確かめる(計画.組().指導者());
        保管庫.作る(計画);
    }

    @Transactional
    public void 計画を取り消す(OJT番号 番号) {
        if (!保管庫.実績(番号).値().isEmpty()) {
            throw new 業務ルール違反("実績がある計画は、取り消せません。先に実績を取り消してください");
        }
        保管庫.計画を取り消す(番号);
    }

    @Transactional
    public void 実績を記録する(新しいOJT実績 実績) {
        OJT計画 計画 = 保管庫.計画().探す(実績.計画())
                .orElseThrow(() -> new 業務ルール違反("この計画は、取り消されています"));
        実績.実施().確かめる(LocalDate.now(時計));
        保管庫.受け持ち工程(計画.組().担当()).確かめる(実績.工程());
        保管庫.記録する(実績);
    }

    @Transactional
    public void 実績を取り消す(OJT番号 番号, int 実績番号) {
        保管庫.実績を取り消す(番号, 実績番号);
    }
}
