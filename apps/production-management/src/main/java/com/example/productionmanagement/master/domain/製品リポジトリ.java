package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 製品リポジトリ。 */
@Repository
public interface 製品リポジトリ {

    製品コード 製品コードを採番する();

    void 登録する(製品 製品);

    製品一覧 すべての製品();
}
