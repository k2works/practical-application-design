package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程を行う場所として選べる場所。 */
@ValueObject
public record 場所一覧(List<場所> 値) {

    public 場所一覧 {
        値 = List.copyOf(値);
    }

    public 場所 選ぶ(場所コード コード) {
        return 値.stream()
                .filter(場所 -> 場所.コード().equals(コード))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("工程を行う場所を選んでください"));
    }
}
