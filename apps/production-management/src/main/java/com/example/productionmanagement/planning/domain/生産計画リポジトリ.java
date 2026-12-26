package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 生産計画リポジトリ。 */
@Repository
public interface 生産計画リポジトリ {

    版一覧 すべての版(対象週 週);

    void 登録する(計画の版 版);
}
