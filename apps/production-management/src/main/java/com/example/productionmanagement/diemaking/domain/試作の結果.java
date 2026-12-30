package com.example.productionmanagement.diemaking.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.金型コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 品質確認日と、台帳に登録した金型と、量産する製品。 */
@ValueObject
public record 試作の結果(LocalDate 品質確認日, 金型コード 金型, 製品コード 製品) {

    static final 試作の結果 まだ = new 試作の結果(null, null, null);
}
