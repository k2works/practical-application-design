package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** その人が受け持つ、金型製作の案件の工程。 */
@ValueObject
public record 受け持ち工程一覧(List<受け持ち工程> 値) {

    public 受け持ち工程一覧 {
        値 = List.copyOf(値);
    }

    public void 確かめる(受け持ち工程 工程) {
        if (!工程.指定なし() && !値.contains(工程)) {
            throw new 業務ルール違反("受け持っている案件の工程を選んでください");
        }
    }
}
