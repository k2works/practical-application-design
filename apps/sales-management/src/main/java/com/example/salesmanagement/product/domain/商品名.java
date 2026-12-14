package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品の名称と読み。
 */
@ValueObject
public record 商品名(String 名称, String 読み) {

    private static final int 最大の文字数 = 100;

    public 商品名 {
        名称 = 検査する(名称, "商品名");
        読み = 検査する(読み, "商品名の読み");
    }

    private static String 検査する(String 文字列, String 項目) {
        if (文字列 == null || 文字列.isBlank() || 文字列.strip().length() > 最大の文字数) {
            throw new 業務ルール違反(項目 + "を 100 文字以内で入力してください");
        }
        return 文字列.strip();
    }
}
