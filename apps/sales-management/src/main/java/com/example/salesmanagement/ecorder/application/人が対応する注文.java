package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 出荷後に EC 側のキャンセルが来て、人が対応する注文。どの荷物か分かるよう、届け先の氏名と配送番号を持つ。
 * 電話・住所は持たない。氏名は画面に出すだけで、監査・ログ・備考には入れない。
 */
@ValueObject
public record 人が対応する注文(EC注文番号 番号, LocalDateTime 注文日時, LocalDateTime 受信日時, String 届け先氏名, String 配送番号) {
}
