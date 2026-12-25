package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.金額;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試作の記録の一覧。古い順に並ぶ。
 */
@ValueObject
public record 試作の記録の一覧(List<試作の記録> 記録) {

    public 試作の記録の一覧 {
        記録 = List.copyOf(記録);
    }

    public static 試作の記録の一覧 なし() {
        return new 試作の記録の一覧(List.of());
    }

    public 試作の記録の一覧 加える(試作の記録 新しい記録) {
        List<試作の記録> 増えた = new ArrayList<>(記録);
        増えた.add(新しい記録);
        return new 試作の記録の一覧(増えた);
    }

    /** 標準原価にする、いちばん新しい試作の原価の見込み。店舗評価（原価 0）は数えない。試作が無ければ空。 */
    public Optional<金額> 最新の試作の原価() {
        return 記録.stream().filter(r -> r.種別() == 評価の種別.試作).reduce((前, 後) -> 後).map(試作の記録::原価見込み);
    }

    public int 件数() {
        return 記録.size();
    }
}
