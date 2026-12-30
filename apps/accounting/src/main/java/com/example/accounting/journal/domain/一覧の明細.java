package com.example.accounting.journal.domain;

import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 一覧の明細。
 * 検索に合った仕訳の、明細の 1 件。仕訳番号は、確定した仕訳だけが持つ。
 */
@ValueObject
public record 一覧の明細(Optional<String> 仕訳番号, LocalDate 起票日, String 摘要, 仕訳区分 区分, 訂正の印 印,
        仕訳貸借明細 明細) {
}
