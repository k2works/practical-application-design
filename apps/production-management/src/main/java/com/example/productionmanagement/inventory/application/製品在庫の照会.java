package com.example.productionmanagement.inventory.application;

import java.util.Optional;
import com.example.productionmanagement.master.domain.取引のある製品;
import com.example.productionmanagement.inventory.domain.在庫の条件;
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
    private final 顧客の製品 顧客の照会;

    public 製品在庫の照会(製品在庫リポジトリ 在庫の保管庫, 製品リポジトリ 製品の保管庫,
            顧客の製品 顧客の照会) {
        this.在庫の保管庫 = 在庫の保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.顧客の照会 = 顧客の照会;
    }

    @Transactional(readOnly = true)
    public 製品別在庫一覧 製品別の在庫() {
        return 在庫の保管庫.製品別の在庫();
    }

    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品();
    }

    @Transactional(readOnly = true)
    public 製品別在庫一覧 絞り込んだ在庫(在庫の条件 条件) {
        製品一覧 製品 = 製品の保管庫.すべての製品();
        Optional<取引のある製品> 取引 = 条件.顧客().map(顧客の照会::取引のある製品);
        return 在庫の保管庫.製品別の在庫().絞る(コード -> 条件.製品が合う(製品.選ぶ(コード))
                && 取引.map(一覧 -> 一覧.含む(コード)).orElse(true));
    }
}
