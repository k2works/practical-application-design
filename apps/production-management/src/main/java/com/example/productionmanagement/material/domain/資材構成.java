package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 製品 1 つ分の資材の構成。 */
@AggregateRoot
public record 資材構成(@Identity 製品コード 製品, 構成の行一覧 行一覧) {

    /** 使う工程は製品の標準工程の中から選び、同じ工程と資材の組は 1 行だけにする。 */
    public void 足せるか確かめる(構成の行 足す行, 標準工程 工程) {
        if (!工程.値().contains(足す行.工程())) {
            throw new 業務ルール違反("この製品の工程を選んでください");
        }
        if (行一覧.同じ工程と資材がある(足す行)) {
            throw new 業務ルール違反("同じ工程と資材は、すでに登録されています");
        }
    }
}
