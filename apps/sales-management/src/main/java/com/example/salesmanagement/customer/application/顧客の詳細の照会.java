package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.提案履歴の照会;
import com.example.salesmanagement.shared.購買履歴の照会;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 顧客の詳細を開く（US-09）。開いたことは、誰が・いつ・どの顧客を、が分かるように監査へ残す。 */
@Service
public class 顧客の詳細の照会 {

    private static final int 履歴の件数 = 10;

    private final 顧客リポジトリ 顧客一覧;
    private final 購買履歴の照会 履歴;
    private final 提案履歴の照会 提案;
    private final 監査の記録 監査;

    public 顧客の詳細の照会(顧客リポジトリ 顧客一覧, 購買履歴の照会 履歴, 提案履歴の照会 提案, 監査の記録 監査) {
        this.顧客一覧 = 顧客一覧;
        this.履歴 = 履歴;
        this.提案 = 提案;
        this.監査 = 監査;
    }

    @Transactional
    public Optional<顧客の詳細> 開く(顧客番号 番号) {
        return 顧客一覧.顧客番号で探す(番号).map(顧客 -> {
            監査.記録する(監査操作.閲覧, new 記録の対象("顧客マスタ", 番号.値()), "顧客の詳細を表示");
            return new 顧客の詳細(顧客, 履歴.照会する(番号, 履歴の件数), 履歴.初回である(番号), 提案.照会する(番号, 履歴の件数));
        });
    }
}
