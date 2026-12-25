package com.example.salesmanagement.productplan.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 企画の判断の記録先。書くのは追記だけ。 */
@Repository
public interface 企画の判断リポジトリ {

    void 記録する(企画番号 番号, 企画の判断 判断);

    /** 新しい順。 */
    企画の判断の一覧 履歴(企画番号 番号);
}
