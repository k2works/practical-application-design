package com.example.accounting.master.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製品系列の一覧。
 * コードの順に並ぶ。
 */
@ValueObject
public record 製品系列の一覧(List<製品系列> 値) {

    public 製品系列の一覧 {
        値 = List.copyOf(値);
    }

    public boolean 含む(製品系列コード コード) {
        return 値.stream().anyMatch(系列 -> 系列.コード().equals(コード));
    }

    public Optional<製品系列> 名称で探す(マスタ名 名称) {
        return 値.stream().filter(系列 -> 系列.名称().equals(名称)).findFirst();
    }

    /** 追加する系列には、今ある番号の次を付ける。 */
    public 製品系列 新しい系列(マスタ名 名称) {
        return new 製品系列(製品系列コード.次の番号(値.stream().map(製品系列::コード).toList()), 名称);
    }
}
