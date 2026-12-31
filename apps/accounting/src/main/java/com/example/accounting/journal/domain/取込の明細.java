package com.example.accounting.journal.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取込ファイルの 1 行を読んだもの。貸借明細の 1 件になる。 */
@ValueObject
record 取込の明細(int 行, String 伝票番号, LocalDate 起票日, 仕訳貸借明細 明細, String 摘要) {
}
