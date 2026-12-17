package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 商品分類に属する商品の窓口。商品と分類は product が持つので、販売の記録を持つ retail が知るのはこの口だけ（ADR-017）。
 * 下位の分類の商品も含む。
 */
@Service
@FunctionalInterface
public interface 分類の商品の照会 {

    /** 分類コード（商品区分のコードなど）に属する商品。分類に商品がなければ空。商品コードの順。 */
    商品コードの一覧 商品(String 分類コード);
}
