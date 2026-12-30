package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.master.domain.工程コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 不良が生まれた工程と、原因の区分。 */
@ValueObject
public record 不良の原因(工程コード 工程, 原因区分 区分) {
}
