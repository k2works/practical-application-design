package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の完了の記録の 1 行。訂正した前の行も残る。理由と訂正理由は、なければ空。 */
@ValueObject
public record 実績の履歴(
        実績番号 番号, int 加工数, 担当者コード 担当者, String 不足理由, LocalDateTime 入力日時, String 実行者,
        String 訂正理由, boolean 訂正済, LocalDateTime 発生日時) {

    /** 作業した日時を指定して後から入れた行。訂正した行は、元の日時を引き継ぐだけなので含めない。 */
    public boolean 後入力() {
        return 訂正理由.isEmpty() && !発生日時.equals(入力日時);
    }
}
