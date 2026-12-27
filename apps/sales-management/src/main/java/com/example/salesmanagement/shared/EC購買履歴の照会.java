package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客の EC での購買履歴の窓口。EC 注文は ecorder が持つので、顧客のコンテキストが知るのはこの口だけ（ADR-015）。
 * 名寄せでいま結んでいる、出荷済の注文だけ。解除したら、その注文は出ない。
 */
@Service
public interface EC購買履歴の照会 {

    /** 新しい順に、最大で件数の行。 */
    購買履歴 照会する(顧客番号 顧客番号, int 件数);

    /** 出荷済の EC 購買が 1 件でもあるか。 */
    boolean 購買がある(顧客番号 顧客番号);
}
