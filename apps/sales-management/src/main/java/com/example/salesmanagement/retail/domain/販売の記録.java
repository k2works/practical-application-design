package com.example.salesmanagement.retail.domain;

import java.time.LocalDateTime;
import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売の確定の記録。確定要求 ID は、端末が確定の操作ごとに発行する。
 */
@ValueObject
public record 販売の記録(UUID 確定要求ID, LocalDateTime 販売日時, String 担当者コード) {
}
