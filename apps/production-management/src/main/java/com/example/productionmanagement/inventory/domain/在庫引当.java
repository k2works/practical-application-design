package com.example.productionmanagement.inventory.domain;

import java.time.LocalDateTime;
import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫を受注明細に割り当てた記録。同じ引当を 2 度記録しないように、要求の番号を残す。 */
@ValueObject
public record 在庫引当(引当の割り当て 割り当て, 引当契機 契機, UUID 要求, LocalDateTime 日時) {
}
