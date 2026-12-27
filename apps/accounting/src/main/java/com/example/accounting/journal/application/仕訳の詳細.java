package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.操作者;
import java.util.Optional;

/**
 * 仕訳の詳細。
 * 下書きには確定の記録がない。
 */
public record 仕訳の詳細(仕訳ID 番号, 仕訳の内容 内容, 操作者 入力者, Optional<確定仕訳> 確定) {
}
