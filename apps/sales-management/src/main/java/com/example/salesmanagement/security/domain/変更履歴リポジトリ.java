package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 変更履歴の保管庫。追記だけで、書き換えない。 */
@Repository
@FunctionalInterface
public interface 変更履歴リポジトリ {

    void 記録する(変更履歴 履歴);
}
