package com.example.productionmanagement.identity.domain;

import java.time.Duration;
import org.jmolecules.ddd.annotation.ValueObject;

/** 何回続けて失敗したら、どれだけの間ログインを止めるか（NFR-S-04）。 */
@ValueObject
public record ロックの決まり(int 回数, Duration 期間) {
}
