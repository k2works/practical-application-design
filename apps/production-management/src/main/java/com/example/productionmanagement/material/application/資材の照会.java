package com.example.productionmanagement.material.application;

import com.example.productionmanagement.material.domain.資材リポジトリ;
import com.example.productionmanagement.material.domain.資材一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 資材を調べる。 */
@Service
public class 資材の照会 {

    private final 資材リポジトリ 保管庫;

    public 資材の照会(資材リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional(readOnly = true)
    public 資材一覧 すべての資材() {
        return 保管庫.すべての資材();
    }
}
