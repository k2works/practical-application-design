package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 役割と操作の対応（US-24）。
 */
@ValueObject
public record 役割操作権限(Map<役割, Set<操作>> 対応) {

    public 役割操作権限 {
        対応 = Map.copyOf(対応.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> Set.copyOf(entry.getValue()))));
    }

    public 操作の集まり 操作(役割 役割) {
        return new 操作の集まり(対応.getOrDefault(役割, Set.of()));
    }

    /** 管理者の操作は変えられない。変えられると、利用者を管理できる人がいなくなるため。 */
    public 役割操作権限 置き換える(役割 対象, 操作の集まり 許す操作) {
        if (対象 == 役割.管理者) {
            throw new 業務ルール違反("管理者の操作は変えられません");
        }
        if (許す操作.値().stream().anyMatch(操作 -> 使わせない(対象, 操作))) {
            throw new 業務ルール違反("この役割には許せません。利用者の管理と出荷後の統合解除は管理者だけ、店舗スタッフは商品の管理・監査ログの参照・前日以前の販売の取消・7 日より前の後入力も使えません");
        }
        Map<役割, Set<操作>> 変更後 = new EnumMap<>(役割.class);
        変更後.putAll(対応);
        変更後.put(対象, 許す操作.値());
        return new 役割操作権限(変更後);
    }

    /**
     * 利用者を管理できると自分を管理者にできるため、管理者にだけ許す。
     * 店舗スタッフには、価格の変更と監査ログも使わせない（NFR-S-11）。
     */
    private static boolean 使わせない(役割 対象, 操作 操作) {
        if (操作 == com.example.salesmanagement.security.domain.操作.利用者の管理
                || 操作 == com.example.salesmanagement.security.domain.操作.出荷後の統合解除) {
            return true;
        }
        return 対象 == 役割.店舗スタッフ
                && (操作 == com.example.salesmanagement.security.domain.操作.商品の管理
                        || 操作 == com.example.salesmanagement.security.domain.操作.監査ログの参照
                        || 操作 == com.example.salesmanagement.security.domain.操作.前日以前の販売の取消
                        || 操作 == com.example.salesmanagement.security.domain.操作.七日より前の後入力);
    }

    /** どれかの役割に許されていれば、その操作ができる。 */
    public boolean 許すか(役割の集まり 役割一覧, 操作 操作) {
        return 役割一覧.役割一覧().stream()
                .anyMatch(役割 -> 対応.getOrDefault(役割, Set.of()).contains(操作));
    }
}
