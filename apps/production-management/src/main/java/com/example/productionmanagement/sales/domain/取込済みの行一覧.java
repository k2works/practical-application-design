package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.顧客側製品コード;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録済みの行の並び。行は、顧客側製品コードで見分ける（発注日は同じ）。 */
@ValueObject
public record 取込済みの行一覧(List<取込済みの行> 値) {

    public 取込済みの行一覧 {
        値 = List.copyOf(値);
    }

    public Optional<取込済みの行> 探す(顧客側製品コード コード) {
        return 値.stream().filter(行 -> 行.コード().equals(コード)).findFirst();
    }
}
