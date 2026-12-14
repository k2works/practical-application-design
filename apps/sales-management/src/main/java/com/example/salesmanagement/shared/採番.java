package com.example.salesmanagement.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Service;

/**
 * 伝票番号の発番。番号の形は、採番の定義で決まる。
 */
@FunctionalInterface
@Service
public interface 採番 {

    String 発番する(String 採番コード, LocalDate 日付);
}
