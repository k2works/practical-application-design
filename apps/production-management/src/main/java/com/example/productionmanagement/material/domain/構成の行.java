package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.master.domain.工程コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品のある工程で、1 個あたりに使う資材。 */
@ValueObject
public record 構成の行(工程コード 工程, 資材コード 資材, 使用量 使用量) {

    boolean 同じ工程と資材(構成の行 ほか) {
        return 工程.equals(ほか.工程) && 資材.equals(ほか.資材);
    }
}
