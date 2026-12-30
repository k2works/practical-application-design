package com.example.accounting.closing.application;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.締めの操作;

/** 利用者の対応が要る締め。期間と、そのきっかけになった最後の操作。 */
public record 締めの通知(会計期間 期間, 締めの操作 操作) {
}
