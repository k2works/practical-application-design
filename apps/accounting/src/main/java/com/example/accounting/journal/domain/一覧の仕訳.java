package com.example.accounting.journal.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 一覧の仕訳。
 * 一覧で 1 行に出す内容。仕訳番号は、確定した仕訳だけが持つ。
 */
@ValueObject
public record 一覧の仕訳(
        仕訳ID 番号, Optional<String> 仕訳番号, LocalDate 起票日, String 摘要, 仕訳区分 区分, BigDecimal 借方合計,
        BigDecimal 貸方合計, 訂正の印 印) {

    public boolean 下書きである() {
        return 仕訳番号.isEmpty();
    }

    public boolean 差額がある() {
        return 借方合計.compareTo(貸方合計) != 0;
    }
}
