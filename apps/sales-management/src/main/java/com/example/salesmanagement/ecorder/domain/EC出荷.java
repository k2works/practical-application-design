package com.example.salesmanagement.ecorder.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の出荷の記録。配送業者が付けた配送番号と、決めた配送方法、出荷した日時。 */
@ValueObject
public record EC出荷(EC注文番号 注文, 配送方法 配送方法, 配送番号 配送番号, LocalDateTime 出荷日時) {

    /** EC に知らせる出荷通知の中身（契約。送信は IT28 の範囲外）。 */
    public 出荷通知 出荷通知() {
        return new 出荷通知(注文.値(), 配送方法.name(), 配送番号.値(), 出荷日時);
    }
}
