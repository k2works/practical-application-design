package com.example.productionmanagement.material.application;

import com.example.productionmanagement.material.domain.資材;
import com.example.productionmanagement.material.domain.資材の内容;
import com.example.productionmanagement.material.domain.資材リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 資材を登録する（US-43）。 */
@Service
public class 資材の登録 {

    private final 資材リポジトリ 保管庫;

    public 資材の登録(資材リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional
    public 資材 登録する(資材の内容 内容) {
        資材 資材 = new 資材(保管庫.資材コードを採番する(), 内容);
        保管庫.登録する(資材);
        return 資材;
    }
}
