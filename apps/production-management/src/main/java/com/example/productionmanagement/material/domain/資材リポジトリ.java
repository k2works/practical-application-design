package com.example.productionmanagement.material.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 資材リポジトリ。 */
@Repository
public interface 資材リポジトリ {

    資材コード 資材コードを採番する();

    void 登録する(資材 資材);

    資材一覧 すべての資材();
}
