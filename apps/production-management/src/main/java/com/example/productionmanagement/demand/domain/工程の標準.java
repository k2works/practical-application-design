package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品の標準工程の 1 つ。設備は最初の設備候補。決めていない項目は null。 */
@ValueObject
public record 工程の標準(製品コード 製品, String 製品名, int 工順, 設備コード 設備, Integer 加工数, Integer 段取分) {
}
