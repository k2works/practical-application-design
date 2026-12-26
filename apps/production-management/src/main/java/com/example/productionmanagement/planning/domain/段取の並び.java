package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある設備のある日の作業を、段取順に並べたもの。 */
@ValueObject
public record 段取の並び(List<段取の行> 値) {

    public 段取の並び {
        値 = List.copyOf(値);
    }

    /** 画面に持たせて、送り返してもらう。 */
    public String 目印() {
        return 値.stream().map(段取の行::目印).collect(Collectors.joining(","));
    }

    /** 隣の作業と段取順を入れ替える。見ていた並びと違えば、断る。 */
    public 段取の入れ替え 入れ替える(段取の移動 移動) {
        if (!目印().equals(移動.見た並び())) {
            throw new 登録済み("他の人が先に並びを変えました。最新の並びを確かめてください");
        }
        int 位置 = IntStream.range(0, 値.size()).filter(番 -> 値.get(番).同じ作業(移動.番号(), 移動.工順())).findFirst()
                .orElseThrow(() -> new 業務ルール違反("並べ替える作業を選び直してください"));
        int 相手 = 位置 + 移動.向き().差();
        if (相手 < 0 || 相手 >= 値.size()) {
            throw new 業務ルール違反("これより" + 移動.向き().name() + "には動かせません");
        }
        段取の行 一つ = 値.get(位置);
        段取の行 他方 = 値.get(相手);
        if (!一つ.動かせる() || !他方.動かせる()) {
            throw new 業務ルール違反("確定した計画に載ったロットの段取順は、変えられません");
        }
        return new 段取の入れ替え(一つ.段取順を変える(他方.予定().段取順()), 他方.段取順を変える(一つ.予定().段取順()));
    }
}
