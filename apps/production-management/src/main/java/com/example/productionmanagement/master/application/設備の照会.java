package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.設備リポジトリ;
import com.example.productionmanagement.master.domain.設備一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 設備の照会。 */
@Service
public class 設備の照会 {

    private final 設備リポジトリ 保管庫;

    public 設備の照会(設備リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional(readOnly = true)
    public 設備一覧 すべての設備() {
        return 保管庫.すべての設備();
    }
}
