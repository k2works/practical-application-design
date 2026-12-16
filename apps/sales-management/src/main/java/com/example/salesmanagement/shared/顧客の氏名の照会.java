package com.example.salesmanagement.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客の氏名を、画面に表示するためだけに答える窓口。顧客のデータは customer が持つので、提案のコンテキストが
 * 知るのはこの口だけ（ADR-015）。受け取った氏名は、保存せず、ログ・監査の備考にも書かない（IT7 Q11）。
 */
@Service
@FunctionalInterface
public interface 顧客の氏名の照会 {

    /** 登録されていない顧客なら空。 */
    Optional<String> 氏名(顧客番号 顧客番号);
}
