package com.example.accounting.closing.application;

import com.example.accounting.period.domain.締めの操作;
import com.example.accounting.period.domain.締めの条件;
import java.util.Optional;

/** 1 つの期間の、締めの条件と最後の操作。 */
public record 締めの詳細(締めの対象 対象, 締めの条件 条件, Optional<締めの操作> 最後の操作) {
}
