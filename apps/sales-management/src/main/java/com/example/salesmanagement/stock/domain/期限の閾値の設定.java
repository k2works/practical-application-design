package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期限間近とする閾値（残日数）の、温度帯別の設定。温度帯は、すべてそろっていなければならない。
 * 初期値は、冷蔵 2 日、冷凍 30 日、常温 7 日（常温は仮定。現場に確認する）。
 */
@ValueObject
public record 期限の閾値の設定(Map<温度帯, Integer> 閾値の日数) {

    public 期限の閾値の設定 {
        Map<温度帯, Integer> 与えられた = 閾値の日数 == null ? Map.of() : 閾値の日数;
        Map<温度帯, Integer> 全温度帯 = new EnumMap<>(温度帯.class);
        for (温度帯 温度 : 温度帯.values()) {
            Integer 日数 = 与えられた.get(温度);
            if (日数 == null) {
                throw new 業務ルール違反("温度帯 " + 温度 + " の閾値がありません");
            }
            if (日数 < 0) {
                throw new 業務ルール違反("閾値は 0 以上で入力してください");
            }
            全温度帯.put(温度, 日数);
        }
        閾値の日数 = Map.copyOf(全温度帯);
    }

    public static 期限の閾値の設定 初期値() {
        return new 期限の閾値の設定(Map.of(温度帯.冷蔵, 2, 温度帯.冷凍, 30, 温度帯.常温, 7));
    }

    public int 日数(温度帯 温度) {
        return 閾値の日数.get(温度);
    }

    /** 1 つの温度帯の閾値を変えた設定。元の設定は変えない。0 以上でなければ断る。 */
    public 期限の閾値の設定 変更する(温度帯 温度, int 日数) {
        Map<温度帯, Integer> 変更後 = new EnumMap<>(閾値の日数);
        変更後.put(温度, 日数);
        return new 期限の閾値の設定(変更後);
    }

    /** ロットの状態。ロットの温度帯の閾値と、今日からの残日数で決める。 */
    public 期限の状態 状態(在庫の行 行, LocalDate 今日) {
        return 期限の状態.判定する(行.残日数(今日), 日数(行.温度帯()));
    }
}
