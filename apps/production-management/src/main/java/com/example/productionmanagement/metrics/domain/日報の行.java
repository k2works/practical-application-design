package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** ある日に完了を登録した、ロットの工程。 */
@ValueObject
public record 日報の行(
        String 設備名, String ロット番号, String 品名, String 工程名, int 加工数, Integer 段取時間, boolean 訂正あり) {
}
