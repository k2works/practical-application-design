package com.example.accounting.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査の対象。
 * 操作した記録。種類は表の名前、キーは利用者が見分けられる番号（科目コード、仕訳番号など）。
 * 指定は、持ち出したときの絞り込みのように、キーに収まらない内容。
 */
@ValueObject
public record 監査の対象(String 種類, String キー, Optional<String> 指定) {

    public 監査の対象(String 種類, String キー) {
        this(種類, キー, Optional.empty());
    }
}
