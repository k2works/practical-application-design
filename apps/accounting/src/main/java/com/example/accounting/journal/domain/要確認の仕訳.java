package com.example.accounting.journal.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 要確認の仕訳。
 * その月に記帳した訂正と決算整理。訂正は、元の仕訳の番号・起票日・金額と、訂正の理由を示す。
 */
@ValueObject
public record 要確認の仕訳(要確認の区分 区分, 仕訳ID 番号, String 仕訳番号, LocalDate 起票日, BigDecimal 金額, String 説明) {
}
