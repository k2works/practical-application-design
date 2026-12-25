package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 操作者。
 * 記録を作成・更新した利用者のログイン ID。
 */
@ValueObject
public record 操作者(String ログインID) {
}
