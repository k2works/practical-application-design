package com.example.productionmanagement.inventory.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検査に合格して、在庫に加える数。もとになった検査の番号を残す。 */
@ValueObject
public record 検査入庫(在庫の鍵 鍵, int 数, String 検査番号, LocalDateTime 日時) {
}
