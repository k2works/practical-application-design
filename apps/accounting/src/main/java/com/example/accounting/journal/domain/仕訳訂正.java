package com.example.accounting.journal.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 仕訳訂正。
 * 確定した仕訳と、打ち消した赤伝、入れ直した黒伝の関係。黒伝がなければ、打ち消しだけ。追記するだけで、変えない。
 */
@AggregateRoot
public record 仕訳訂正(@Identity 仕訳ID 元, 仕訳ID 赤伝, Optional<仕訳ID> 黒伝, 訂正の記録 記録) {
}
