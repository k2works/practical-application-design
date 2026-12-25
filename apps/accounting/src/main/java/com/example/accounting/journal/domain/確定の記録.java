package com.example.accounting.journal.domain;

import com.example.accounting.shared.操作者;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 確定の記録。
 * 誰が、いつ、どの要求で確定したか。
 */
@ValueObject
public record 確定の記録(確定要求ID 要求, 操作者 確定者, LocalDateTime 日時) {
}
