package com.example.productionmanagement.production.domain;

import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 入力の画面を開くたびに変わる番号。同じ登録が 2 度届いたことを見つける。 */
@ValueObject
public record 確定要求ID(UUID 値) {
}
