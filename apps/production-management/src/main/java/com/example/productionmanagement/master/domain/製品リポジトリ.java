package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 製品リポジトリ。 */
@Repository
public interface 製品リポジトリ {

    製品コード 製品コードを採番する();

    /** 製品と、その標準工程を登録する。 */
    void 登録する(製品 製品);

    製品一覧 すべての製品();

    標準工程 標準工程(製品コード コード);
}
