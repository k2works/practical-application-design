package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録した順の資材。 */
@ValueObject
public record 資材一覧(List<資材> 値) {

    public 資材一覧 {
        値 = List.copyOf(値);
    }

    public Optional<資材> 探す(資材コード コード) {
        return 値.stream().filter(資材 -> 資材.コード().equals(コード)).findFirst();
    }

    /** 画面で選んだ資材コードから決める。 */
    public 資材 選ぶ(資材コード コード) {
        return 探す(コード).orElseThrow(() -> new 業務ルール違反("資材を選んでください"));
    }
}
