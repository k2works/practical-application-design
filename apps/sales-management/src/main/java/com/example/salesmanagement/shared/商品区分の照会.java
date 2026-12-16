package com.example.salesmanagement.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Service;

/**
 * 商品の区分（食肉・加工品など）の窓口。商品のデータは product が持つので、売上のコンテキストが知るのはこの口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 商品区分の照会 {

    /** 商品の区分の名前。商品がなければ空。 */
    Optional<String> 区分(商品コード 商品コード);
}
