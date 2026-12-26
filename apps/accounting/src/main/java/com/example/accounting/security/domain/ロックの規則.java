package com.example.accounting.security.domain;

import java.time.Duration;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ロックの規則。
 * 続けて何回失敗したら、どれだけの間ログインを受け付けないか（NFR-S-04）。
 */
@ValueObject
public record ロックの規則(int 回数, Duration 長さ) {

    public ロックの規則 {
        if (回数 < 1 || !長さ.isPositive()) {
            throw new IllegalArgumentException("ロックまでの回数と、ロックの長さは、正の値にする");
        }
    }
}
