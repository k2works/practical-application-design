package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * いま操作している利用者が、出荷後の EC 顧客の統合を解除できるか（管理者だけ）。役割は security が持つので、
 * EC 注文の側はこの口だけを知る。
 */
@Service
@FunctionalInterface
public interface 出荷後の統合解除の権限 {

    boolean 持つ();
}
