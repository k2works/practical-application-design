package com.example.salesmanagement.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 最後に買った日の範囲。以降・以前は、どちらか一方だけでもよい（空は、その向きに限りが無い）。 */
@ValueObject
public record 最終購入日の範囲(LocalDate 以降, LocalDate 以前) {

    public 最終購入日の範囲 {
        if (以降 != null && 以前 != null && 以降.isAfter(以前)) {
            throw new 業務ルール違反("最終購入日の範囲の向きが逆です");
        }
    }

    public static 最終購入日の範囲 なし() {
        return new 最終購入日の範囲(null, null);
    }

    public boolean 指定あり() {
        return 以降 != null || 以前 != null;
    }
}
