package com.example.accounting.journal.domain;

import com.example.accounting.shared.会計期間ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 新しい下書き。
 * まだ保存していない下書き。
 */
@ValueObject
public record 新しい下書き(保存要求ID 要求, 仕訳の内容 内容, 会計期間ID 期間, LocalDate 入力日) {
}
