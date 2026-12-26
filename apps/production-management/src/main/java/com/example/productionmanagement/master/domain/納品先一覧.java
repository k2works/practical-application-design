package com.example.productionmanagement.master.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの顧客の納品先。番号の順に並ぶ。 */
@ValueObject
public record 納品先一覧(List<納品先> 値) {

    public 納品先一覧 {
        値 = List.copyOf(値);
    }

    public Optional<納品先> 探す(int 番号) {
        return 値.stream().filter(納品先 -> 納品先.番号() == 番号).findFirst();
    }

    納品先 既定にする(int 番号) {
        return 探す(番号).orElse(納品先.未定);
    }

    /** 納品先は消さないので、件数の次の番号は使われていない。 */
    public 納品先 次に足す(納品先の内容 内容) {
        return new 納品先(値.size() + 1, 内容);
    }
}
