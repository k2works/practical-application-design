package com.example.accounting.master.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 科目の変更内容。
 */
@ValueObject
public record 科目の変更内容(勘定科目名 名称, Optional<費用区分> 費用の区分, 表示順 表示順, boolean 取引先必須) {
}
