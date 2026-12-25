package com.example.accounting.ledger.application;

import com.example.accounting.ledger.domain.合計残高試算表;

/**
 * 試算表の照会結果。
 * 試算表と、同じ期間に残っている下書きの件数。下書きの金額は、試算表に入らない。
 */
public record 試算表の照会結果(合計残高試算表 試算表, int 下書きの件数) {
}
