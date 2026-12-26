package com.example.productionmanagement.inventory.application;

import com.example.productionmanagement.inventory.domain.製品別在庫一覧;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品在庫の照会。 */
@Service
public class 製品在庫の照会 {

    private final 製品在庫リポジトリ 在庫の保管庫;
    private final 製品リポジトリ 製品の保管庫;

    public 製品在庫の照会(製品在庫リポジトリ 在庫の保管庫, 製品リポジトリ 製品の保管庫) {
        this.在庫の保管庫 = 在庫の保管庫;
        this.製品の保管庫 = 製品の保管庫;
    }

    @Transactional(readOnly = true)
    public 製品別在庫一覧 製品別の在庫() {
        return 在庫の保管庫.製品別の在庫();
    }

    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品();
    }
}
