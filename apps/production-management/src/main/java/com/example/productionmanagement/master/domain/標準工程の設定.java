package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品に設定する標準工程。工程の順に並ぶ。作ってあるロットの工程は、変えても変わらない。 */
@ValueObject
public record 標準工程の設定(List<工程の基準> 値) {

    public 標準工程の設定 {
        値 = List.copyOf(値);
    }

    public Optional<工程の基準> 探す(工程コード 工程) {
        return 値.stream().filter(基準 -> 基準.工程().equals(工程)).findFirst();
    }

    /** その工程に決めてある使用金型の名称。決めていなければ空。 */
    public String 使用金型の名称(工程コード 工程, 金型一覧 金型) {
        return 探す(工程).map(基準 -> 金型.名称(基準.段取().使用金型())).orElse("");
    }

    /** 工程の順番。1 から数え、使わない工程では 0。 */
    public int 順番(工程コード 工程) {
        return 値.stream().map(工程の基準::工程).toList().indexOf(工程) + 1;
    }

    /** 製品区分で使える工程だけか、選んだ設備と金型が使えるかを確かめる。 */
    public void 確かめる(製品区分 区分, 標準工程の選択肢 選択肢) {
        if (値.isEmpty()) {
            throw new 業務ルール違反("使う工程に、順番を入力してください");
        }
        値.forEach(基準 -> {
            区分.工程を使えるか確かめる(基準.工程(), 選択肢.工程());
            設備を確かめる(基準, 選択肢.設備());
            段取を確かめる(基準, 選択肢.金型());
        });
    }

    private static void 設備を確かめる(工程の基準 基準, 設備一覧 設備) {
        if (!基準.設備候補().値().stream().allMatch(設備.工程の設備(基準.工程())::含む)) {
            throw new 業務ルール違反("設備の候補を選び直してください");
        }
    }

    private static void 段取を確かめる(工程の基準 基準, 金型一覧 金型) {
        段取の基準 段取 = 基準.段取();
        if (!段取.equals(段取の基準.なし) && !基準.工程().金型を使う()) {
            throw new 業務ルール違反("使用金型と標準段取時間は、プレス加工だけに設定できます");
        }
        if (段取.使用金型() != null && !金型.含む(段取.使用金型())) {
            throw new 業務ルール違反("使用金型を選び直してください");
        }
    }
}
