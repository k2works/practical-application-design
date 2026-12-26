package com.example.accounting.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査の結果。
 * 操作が成功したか、失敗したか。失敗では、理由を持つ。
 */
@ValueObject
public record 監査の結果(Optional<String> 失敗の理由) {

    public static 監査の結果 成功() {
        return new 監査の結果(Optional.empty());
    }

    public static 監査の結果 失敗(String 理由) {
        return new 監査の結果(Optional.of(理由));
    }

    public boolean 成功した() {
        return 失敗の理由.isEmpty();
    }
}
