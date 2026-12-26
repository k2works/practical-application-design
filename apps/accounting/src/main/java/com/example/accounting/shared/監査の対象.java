package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査の対象。
 * 操作した記録。種類は表の名前、キーは利用者が見分けられる番号（科目コード、仕訳番号など）。
 */
@ValueObject
public record 監査の対象(String 種類, String キー) {
}
