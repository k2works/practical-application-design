package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品区分。 */
@ValueObject
public enum 製品区分 {

    プレス加工製品,
    板金加工製品;

    /** 登録のときに付ける標準工程。 */
    public 標準工程 標準工程() {
        return switch (this) {
            case プレス加工製品 -> 標準工程.並べる("PRESS", "ASM", "FINISH");
            case 板金加工製品 -> 標準工程.並べる();
        };
    }

    /** 標準工程に設定できる工程。後から登録した工程も使える。板金加工の工程は、Phase 1 では扱わない。 */
    public 工程一覧 使える工程(工程一覧 すべての工程) {
        return switch (this) {
            case プレス加工製品 -> new 工程一覧(
                    すべての工程.値().stream().filter(工程 -> !工程.コード().板金加工である()).toList());
            case 板金加工製品 -> new 工程一覧(List.of());
        };
    }

    void 工程を使えるか確かめる(工程コード 工程, 工程一覧 すべての工程) {
        if (!使える工程(すべての工程).含む(工程)) {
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
