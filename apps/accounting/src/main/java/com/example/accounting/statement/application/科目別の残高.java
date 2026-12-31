package com.example.accounting.statement.application;

import com.example.accounting.ledger.domain.合計残高試算表;
import com.example.accounting.ledger.domain.照会する期間;

/** 科目別の残高の出力の内容。期間と、その期間の合計残高試算表。 */
public record 科目別の残高(照会する期間 期間, 合計残高試算表 試算表) {
}
