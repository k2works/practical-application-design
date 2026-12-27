package com.example.salesmanagement.ecorder.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * EC への出荷通知の中身（契約。H19・G7）。EC 基盤の製品が決まってから送信を作る。いまは形だけで、
 * 送る側（アダプター）は無い。顧客の個人情報は含めない。
 */
@ValueObject
public record 出荷通知(String 注文番号, String 配送方法, String 配送番号, LocalDateTime 出荷日時) {
}
