package com.example.productionmanagement.identity.domain;

import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 人の利用者が持つ役割。 */
@ValueObject
public record 役割の集まり(Set<役割> 値) {

    private static final Set<役割> 現場 = Set.of(役割.製造課, 役割.品質管理課);

    public 役割の集まり {
        値 = Set.copyOf(値);
    }

    /** 共用端末の利用者が持てる役割か。 */
    boolean 現場の一つだけである() {
        return 値.size() == 1 && 現場.containsAll(値);
    }

    /** 兼務の利用者は、どれかの役割で許されれば使える。 */
    public boolean できる(操作 操作) {
        return 値.stream().anyMatch(操作::許す);
    }

    /** 画面に並べる順につなぐ。 */
    public String 表示() {
        return 値.stream().sorted().map(Enum::name).collect(Collectors.joining("、"));
    }
}
