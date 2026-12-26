package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 1 つの製品の在庫の単位。古い順に並ぶ。
 * 増える差異は最後の単位に足し、減る差異は古い単位の未引当から引き、足りなければ引当済みからも引く。
 */
@ValueObject
public record 調整する在庫(List<製品在庫> 値) {

    public 調整する在庫 {
        値 = List.copyOf(値);
    }

    public 在庫の調整一覧 割り付ける(int 差異) {
        if (差異 > 0) {
            return new 在庫の調整一覧(List.of(new 在庫の調整(値.getLast().鍵(), 差異)));
        }
        return 減らす(-差異);
    }

    private 在庫の調整一覧 減らす(int 数) {
        if (数 > 値.stream().mapToInt(製品在庫::在庫数).sum()) {
            throw new 業務ルール違反("棚卸の後に在庫が減ったので、調整できません。引当と出荷を確かめてください");
        }
        int[] 未引当から = 順に引く(値.stream().mapToInt(在庫 -> Math.max(0, 在庫.未引当数())).toArray(), 数);
        int[] 残りの在庫 = IntStream.range(0, 値.size()).map(位置 -> 値.get(位置).在庫数() - 未引当から[位置]).toArray();
        int[] 引当済みから = 順に引く(残りの在庫, 数 - Arrays.stream(未引当から).sum());
        return new 在庫の調整一覧(IntStream.range(0, 値.size())
                .filter(位置 -> 未引当から[位置] + 引当済みから[位置] > 0)
                .mapToObj(位置 -> new 在庫の調整(値.get(位置).鍵(), -未引当から[位置] - 引当済みから[位置]))
                .toList());
    }

    /** 上限の範囲で、前から順に引く数。 */
    private static int[] 順に引く(int[] 上限, int 数) {
        return IntStream.range(0, 上限.length)
                .map(位置 -> Math.clamp((long) 数 - Arrays.stream(上限, 0, 位置).sum(), 0, 上限[位置]))
                .toArray();
    }
}
