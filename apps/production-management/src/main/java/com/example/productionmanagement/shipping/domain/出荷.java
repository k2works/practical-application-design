package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 納品先へ送る、ひとまとまりの出荷。 */
@AggregateRoot
public record 出荷(
        @Identity 出荷番号 番号, 受注明細番号 受注明細, LocalDate 出荷予定日, 確定要求ID 要求, 出荷明細一覧 明細, 出荷状態 状態) {

    /** 応答が届かずに送り直された指示かどうか。要求の番号で見つけた出荷と比べる。 */
    public boolean 同じ指示である(受注明細番号 相手, 指示の内容 内容) {
        return 受注明細.equals(相手) && 出荷予定日.equals(内容.出荷予定日());
    }
}
