package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 登録する商品の取扱い。商品区分と温度帯は product が持つので、名前の文字列で渡し、product が値にする。
 */
@ValueObject
public record 取扱の指定(String 商品区分名, 販売単位 単位, String 温度帯名) {
}
