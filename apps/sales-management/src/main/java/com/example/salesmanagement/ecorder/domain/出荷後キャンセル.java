package com.example.salesmanagement.ecorder.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷済の注文に EC 側のキャンセルが来た記録。人が対応する注文の元になる。個人情報は持たない。 */
@ValueObject
public record 出荷後キャンセル(EC注文番号 注文, LocalDateTime 受信日時) {
}
