package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客が登録されているかの窓口。顧客のデータは customer が持つので、販売のコンテキストが知るのはこの口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 顧客の存在の照会 {

    boolean 存在する(顧客番号 顧客番号);
}
