package com.example.accounting.master.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 新しい製品。
 * 登録で入力する内容。系列は、まだ決まっていないことがある。
 */
@ValueObject
public record 新しい製品(製品コード コード, マスタ名 名称, 製品系列の指定 系列, Optional<税区分コード> 既定の税区分) {
}
