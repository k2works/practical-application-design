package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 仕入先の一覧を、画面で選ばせるための窓口。取引先は customer が持つので、stock が知るのはこの口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 仕入先の照会 {

    /** 取引禁止でない仕入先。コードの順。 */
    仕入先の一覧 一覧();

    /** 取引禁止でない仕入先として登録されているコードか。 */
    default boolean 登録されている(String コード) {
        return 一覧().仕入先().stream().anyMatch(仕入先 -> 仕入先.コード().equals(コード));
    }
}
