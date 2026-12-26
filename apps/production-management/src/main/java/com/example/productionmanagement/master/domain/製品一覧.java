package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録した順の製品。 */
@ValueObject
public record 製品一覧(List<製品> 値) {

    public 製品一覧 {
        値 = List.copyOf(値);
    }

    /** 新しい受注で使える製品。無効にした製品を除く。 */
    public 製品一覧 使える製品() {
        return new 製品一覧(値.stream().filter(製品 -> !製品.状態().停止中()).toList());
    }

    public Optional<製品> 探す(製品コード コード) {
        return 値.stream().filter(製品 -> 製品.コード().equals(コード)).findFirst();
    }

    /** 画面で選んだ製品コードから決める。 */
    public 製品 選ぶ(製品コード コード) {
        return 探す(コード).orElseThrow(() -> new 業務ルール違反("製品を選んでください"));
    }
}
