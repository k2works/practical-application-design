package com.example.accounting.journal.domain;

import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/** 残す取り込みの記録。 */
@ValueObject
public record 新しい取込(取込種別 種別, String ファイル名, String ハッシュ, int 件数, 金額 合計金額) {
}
