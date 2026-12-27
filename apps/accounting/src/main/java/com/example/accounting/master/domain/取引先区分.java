package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 取引先区分。
 * 相手との取引の立場。
 */
@ValueObject
public enum 取引先区分 {
    取り扱い店("取り扱い店"),
    OEM委託先("OEM 委託先"),
    仕入先("仕入先"),
    その他("その他");

    private final String 業務での呼び名;

    取引先区分(String 名称) {
        業務での呼び名 = 名称;
    }

    /** 名称には、Java の名前に使えない文字がある。 */
    public static 取引先区分 名称から(String 名称) {
        return Stream.of(values()).filter(区分 -> 区分.業務での呼び名.equals(名称)).findFirst()
                .orElseThrow(() -> new 業務ルール違反("区分を選んでください。"));
    }

    public String 名称() {
        return 業務での呼び名;
    }
}
