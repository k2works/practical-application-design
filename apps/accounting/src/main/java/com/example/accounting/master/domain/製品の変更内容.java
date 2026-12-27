package com.example.accounting.master.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製品の変更内容。
 * コードは変えられないので、含めない。
 */
@ValueObject
public record 製品の変更内容(マスタ名 名称, 製品系列の指定 系列, Optional<税区分コード> 既定の税区分) {
}
