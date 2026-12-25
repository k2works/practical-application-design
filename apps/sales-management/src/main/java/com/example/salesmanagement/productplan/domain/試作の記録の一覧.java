package com.example.salesmanagement.productplan.domain;

import java.util.ArrayList;
import java.util.List;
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

    public int 件数() {
        return 記録.size();
    }
}
