package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客の提案履歴の窓口。提案の記録は proposal が持つので、顧客のコンテキストが知るのはこの口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 提案履歴の照会 {

    /** 新しい順に、最大で件数の行。 */
    提案の記録の一覧 照会する(顧客番号 顧客番号, int 件数);
}
