package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import org.jmolecules.ddd.annotation.Repository;

/** OJT の計画と実績のリポジトリ。 */
@Repository
public interface OJTリポジトリ {

    OJT計画一覧 計画();

    void 作る(新しいOJT計画 計画);

    void 計画を取り消す(OJT番号 番号);

    OJT実績一覧 実績(OJT番号 番号);

    受け持ち工程一覧 受け持ち工程(担当者コード 担当);

    void 記録する(新しいOJT実績 実績);

    void 実績を取り消す(OJT番号 番号, int 実績番号);
}
