package com.example.accounting.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 変更の前後。
 * マスタの変更で、何が何に変わったか。新しく作ったときは、前がない。
 */
@ValueObject
public record 変更の前後(Optional<記録の内容> 前, 記録の内容 後) {

    public static 変更の前後 新しく作った(記録の内容 後) {
        return new 変更の前後(Optional.empty(), 後);
    }

    public static 変更の前後 変えた(記録の内容 前, 記録の内容 後) {
        return new 変更の前後(Optional.of(前), 後);
    }
}
