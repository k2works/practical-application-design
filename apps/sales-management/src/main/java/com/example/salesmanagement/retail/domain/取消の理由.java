package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 販売を取り消す理由。必須で、その他は備考で補う。 */
@ValueObject
public enum 取消の理由 {
    入力の誤り,
    客の都合,
    商品の誤り,
    その他;

    public static 取消の理由 名称から(String 名称) {
        return Arrays.stream(values()).filter(理由 -> 理由.name().equals(名称)).findFirst()
                .orElseThrow(() -> new 業務ルール違反("取消の理由を選んでください"));
    }
}
