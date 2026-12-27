package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷後に EC 側のキャンセルが来て、人が対応する注文。個人情報は持たない。 */
@ValueObject
public record 人が対応する注文(EC注文番号 番号, LocalDateTime 注文日時, LocalDateTime 受信日時) {
}
