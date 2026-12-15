package com.example.salesmanagement.security.domain;

import java.time.Duration;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 何回続けて失敗したら、どれだけの間ロックするか（NFR-S-04）。
 */
@ValueObject
public record ロックの規則(int 上限の回数, Duration ロックする時間) {
}
