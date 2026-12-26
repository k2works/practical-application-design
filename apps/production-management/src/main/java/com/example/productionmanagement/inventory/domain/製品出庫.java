package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.shipping.domain.出荷番号;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 引き当てた在庫を出荷する。もとになった出荷の番号と行を残す。 */
@ValueObject
public record 製品出庫(引当の残り 引当, String 出荷番号, int 出荷行番号, LocalDateTime 日時) {
}
