package com.example.accounting.master.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 取引先の変更内容。
 * コードは変えられないので、含めない。
 */
@ValueObject
public record 取引先の変更内容(マスタ名 名称, 取引先区分 区分, Optional<登録番号> 番号) {
}
