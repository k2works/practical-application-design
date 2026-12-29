package com.example.productionmanagement.material.application;

import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.material.domain.資材構成;
import com.example.productionmanagement.material.domain.資材構成リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品の資材の構成と、選べる製品と工程を調べる。 */
@Service
public class 資材構成の照会 {

    private final 資材構成リポジトリ 保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final 工程リポジトリ 工程の保管庫;

    public 資材構成の照会(資材構成リポジトリ 保管庫, 製品リポジトリ 製品の保管庫, 工程リポジトリ 工程の保管庫) {
        this.保管庫 = 保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.工程の保管庫 = 工程の保管庫;
    }

    @Transactional(readOnly = true)
    public 製品一覧 すべての製品() {
        return 製品の保管庫.すべての製品();
    }

    @Transactional(readOnly = true)
    public 資材構成 構成(製品コード 製品) {
        return 保管庫.構成(製品);
    }

    @Transactional(readOnly = true)
    public 標準工程 標準工程(製品コード 製品) {
        return 製品の保管庫.標準工程(製品);
    }

    @Transactional(readOnly = true)
    public 工程一覧 すべての工程() {
        return 工程の保管庫.すべての工程();
    }
}
