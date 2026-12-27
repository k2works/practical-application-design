package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.仕訳訂正;
import java.util.Optional;

/**
 * 訂正の説明。
 * 訂正の関係と、関わる仕訳の番号。
 */
public record 訂正の説明(仕訳訂正 訂正, 仕訳番号 元, 仕訳番号 赤伝, Optional<仕訳番号> 黒伝) {
}
