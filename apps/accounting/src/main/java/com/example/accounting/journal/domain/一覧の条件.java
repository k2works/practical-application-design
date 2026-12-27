package com.example.accounting.journal.domain;

import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 一覧の条件。
 * 起票日の範囲と状態で絞る。指定のないものは絞らない。
 */
@ValueObject
public record 一覧の条件(Optional<LocalDate> 開始日, Optional<LocalDate> 終了日, Optional<仕訳の状態> 状態) {
}
