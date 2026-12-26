package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客コード順の顧客。 */
@ValueObject
public record 顧客一覧(List<顧客> 値) {

    public 顧客一覧 {
        値 = List.copyOf(値);
    }

    public 顧客一覧 発注方式で絞る(発注方式 方式) {
        return new 顧客一覧(値.stream().filter(顧客 -> 顧客.内容().方式() == 方式).toList());
    }

    public Optional<顧客> 探す(顧客コード コード) {
        return 値.stream().filter(顧客 -> 顧客.コード().equals(コード)).findFirst();
    }

    /** 画面で選んだ顧客コードから決める。 */
    public 顧客 選ぶ(顧客コード コード) {
        return 探す(コード).orElseThrow(() -> new 業務ルール違反("顧客を選んでください"));
    }
}
