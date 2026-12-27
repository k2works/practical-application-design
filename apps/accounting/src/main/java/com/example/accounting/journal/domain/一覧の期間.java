package com.example.accounting.journal.domain;

import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 一覧の期間。
 * 起票日の範囲。下書きは期間を問わずに足すこともできる（一覧の最初の表示）。
 */
@ValueObject
public record 一覧の期間(Optional<LocalDate> 開始日, Optional<LocalDate> 終了日, boolean 下書きは期間を問わない) {
}
