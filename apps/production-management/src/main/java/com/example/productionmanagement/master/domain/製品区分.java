package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品区分。 */
@ValueObject
public enum 製品区分 {

    プレス加工製品,
    板金加工製品;

    /** 登録のときに付ける標準工程。製品ごとの変更は Bolt 3 で足す。 */
    public 標準工程 標準工程() {
        return switch (this) {
            case プレス加工製品 -> 標準工程.並べる("PRESS", "ASM", "FINISH");
            case 板金加工製品 -> 標準工程.並べる();
        };
    }

    /** 画面で選んだ名前から決める。 */
    public static 製品区分 選ぶ(String 名前) {
        return Arrays.stream(values())
                .filter(区分 -> 区分.name().equals(名前))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("製品区分を選んでください"));
    }
}
