package com.example.accounting.security.domain;

import com.example.accounting.shared.操作;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 役割。
 * 利用者の業務上の立場。使える操作を決める（US-25）。
 */
@ValueObject
public enum 役割 {
    経理担当者("経理担当者", Set.of(操作.仕訳の記帳, 操作.仕訳の照会, 操作.試算表の照会, 操作.勘定科目の照会, 操作.勘定科目の保守,
            操作.製品と取引先の照会, 操作.製品と取引先の保守, 操作.締めの照会, 操作.締めの申請)),
    管理部門の責任者("管理部門の責任者", EnumSet.complementOf(EnumSet.of(操作.締めの承認))),
    社長("社長", Set.of(操作.仕訳の照会, 操作.試算表の照会, 操作.勘定科目の照会, 操作.製品と取引先の照会, 操作.会計期間の照会,
            操作.締めの照会, 操作.締めの承認, 操作.監査ログの照会)),
    税理士("税理士", Set.of(操作.仕訳の照会, 操作.試算表の照会)),
    /** Phase 1 では、使える操作がない。販売担当者も同じ。 */
    企画開発担当者("企画・開発担当者", Set.of()),
    販売担当者("販売担当者", Set.of());

    private final String 業務での呼び名;
    private final Set<操作> 使える操作;

    役割(String 名称, Set<操作> 使える操作) {
        業務での呼び名 = 名称;
        this.使える操作 = 使える操作;
    }

    /** 名称には、Java の名前に使えない文字がある。 */
    public static 役割 名称から(String 名称) {
        return Stream.of(values()).filter(役割 -> 役割.業務での呼び名.equals(名称)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("役割がありません: " + 名称));
    }

    public String 名称() {
        return 業務での呼び名;
    }

    public boolean 使える操作がある() {
        return !使える操作.isEmpty();
    }

    public boolean 許す(操作 操作) {
        return 使える操作.contains(操作);
    }
}
