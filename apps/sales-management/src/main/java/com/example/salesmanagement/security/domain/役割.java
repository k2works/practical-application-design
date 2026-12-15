package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者の役割。兼務できる。
 */
@ValueObject
public enum 役割 {
    店舗スタッフ("店舗スタッフ"),
    EC担当("EC 担当"),
    卸売営業("卸売営業"),
    工場("工場"),
    経理("経理"),
    経営("経営"),
    管理者("管理者");

    private final String 表示名;

    役割(String 表示名) {
        this.表示名 = 表示名;
    }

    public String 名称() {
        return 表示名;
    }

    public static 役割 名称から(String 名称) {
        return Arrays.stream(values())
                .filter(候補 -> 候補.表示名.equals(名称))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("役割を選んでください"));
    }
}
