package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品の照会。 */
@Service
public class 製品の照会 {

    private final 製品リポジトリ 保管庫;

    public 製品の照会(製品リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional(readOnly = true)
    public 製品一覧 すべての製品() {
        return 保管庫.すべての製品();
    }
}
