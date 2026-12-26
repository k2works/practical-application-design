package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品区分。 */
@ValueObject
public enum 製品区分 {

    プレス加工製品,
    板金加工製品;

    /** 登録のときに付ける標準工程。設定できる工程も、この中に限る。 */
    public 標準工程 標準工程() {
        return switch (this) {
            case プレス加工製品 -> 標準工程.並べる("PRESS", "ASM", "FINISH");
            case 板金加工製品 -> 標準工程.並べる();
        };
    }

    void 工程を使えるか確かめる(工程コード 工程, 工程一覧 すべての工程) {
        if (!標準工程().値().contains(工程)) {
            throw new 業務ルール違反("%sには、%sの工程を設定できません".formatted(name(), すべての工程.名称(工程)));
        }
    }

    /** 画面で選んだ名前から決める。 */
    public static 製品区分 選ぶ(String 名前) {
        return Arrays.stream(values())
                .filter(区分 -> 区分.name().equals(名前))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("製品区分を選んでください"));
    }
}
