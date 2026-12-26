package com.example.salesmanagement.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Service;

/**
 * 商品の名称を、画面に表示するためだけに答える窓口。商品のデータは product が持つので、EC 注文のコンテキストが
 * 知るのはこの口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 商品名の照会 {

    /** 商品の名称。商品がなければ空。 */
    Optional<String> 名称(商品コード 商品コード);
}
