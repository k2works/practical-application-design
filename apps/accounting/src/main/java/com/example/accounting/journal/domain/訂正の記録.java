package com.example.accounting.journal.domain;

import com.example.accounting.shared.操作者;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 訂正の記録。
 * なぜ、誰が、いつ、どの要求で訂正したか。
 */
@ValueObject
public record 訂正の記録(訂正理由 理由, 操作者 訂正者, LocalDateTime 日時, 訂正要求ID 要求) {
}
