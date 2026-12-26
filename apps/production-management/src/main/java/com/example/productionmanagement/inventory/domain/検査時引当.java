package com.example.productionmanagement.inventory.domain;

import java.time.LocalDateTime;
import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検査の登録に続けて、在庫を受注明細に割り当てる数。検査と同じ要求の番号を残す。 */
@ValueObject
public record 検査時引当(在庫の鍵 鍵, 引当先 先, int 数, UUID 要求, LocalDateTime 日時) {
}
