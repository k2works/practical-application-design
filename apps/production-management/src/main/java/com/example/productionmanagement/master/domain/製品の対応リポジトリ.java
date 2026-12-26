package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 顧客別製品コードのリポジトリ。 */
@Repository
public interface 製品の対応リポジトリ {

    製品の対応一覧 顧客の対応(顧客コード 顧客);

    /** 同じ顧客で同じ顧客側製品コードがあれば、登録せずに false を返す。 */
    boolean 対応づける(顧客コード 顧客, 製品の対応 対応);

    void 外す(顧客コード 顧客, 顧客側製品コード 顧客側);
}
