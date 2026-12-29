package com.example.salesmanagement.ecorder.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷を指示したあとに、EC 側のキャンセルで取り消された注文。梱包を始めていたら止める。個人情報は持たない。 */
@ValueObject
public record 取り消された出荷指示(EC注文番号 注文, LocalDateTime 取り消した日時) {
}
