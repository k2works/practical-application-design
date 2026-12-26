package com.example.productionmanagement.inventory.domain;

import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 回の引当のうち、まだ出荷していない数。引当は、引き当てたときの要求の番号で指す。 */
@ValueObject
public record 引当の残り(UUID 引当, 在庫の鍵 鍵, int 数) {
}
