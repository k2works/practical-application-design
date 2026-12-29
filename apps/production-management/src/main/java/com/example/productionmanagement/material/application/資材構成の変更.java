package com.example.productionmanagement.material.application;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.material.domain.構成の行;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材構成リポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品の資材の構成を変える（US-43）。 */
@Service
public class 資材構成の変更 {

    private final 資材構成リポジトリ 保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final 資材の照会 資材の照会;

    public 資材構成の変更(資材構成リポジトリ 保管庫, 製品リポジトリ 製品の保管庫, 資材の照会 資材の照会) {
        this.資材の照会 = 資材の照会;
        this.保管庫 = 保管庫;
        this.製品の保管庫 = 製品の保管庫;
    }

    @Transactional
    public void 足す(製品コード 製品, 構成の行 行) {
        資材の照会.すべての資材().選ぶ(行.資材());
        保管庫.構成(製品).足せるか確かめる(行, 製品の保管庫.標準工程(製品));
        if (!保管庫.足す(製品, 行)) {
            throw new 業務ルール違反("同じ工程と資材は、すでに登録されています");
        }
    }

    @Transactional
    public void 外す(製品コード 製品, 工程コード 工程, 資材コード 資材) {
        保管庫.外す(製品, 工程, 資材);
    }
}
