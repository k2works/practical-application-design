package com.example.accounting.statement.application;

import java.time.LocalDate;
import java.util.Optional;

/** 比較の対象の 1 列。対象の月の会計期間か残高がなければ、表はない。 */
public record 比較の列<T>(比較の対象 対象, LocalDate 末日, Optional<T> 表) {
}
