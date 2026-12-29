package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import org.jmolecules.ddd.annotation.Repository;

/** 資材構成リポジトリ。 */
@Repository
public interface 資材構成リポジトリ {

    資材構成 構成(製品コード 製品);

    /** 同じ工程と資材の行がすでにあれば、何もせず false を返す。 */
    boolean 足す(製品コード 製品, 構成の行 行);

    void 外す(製品コード 製品, 工程コード 工程, 資材コード 資材);
}
