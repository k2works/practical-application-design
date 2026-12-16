package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 顧客の案内の希望（可・不可）を変える（US-10）。変えたことは監査へ残すが、氏名や変更後の値は備考に書かない。
 */
@Service
public class 案内可否の変更 {

    private final 顧客リポジトリ 顧客一覧;
    private final 監査の記録 監査;

    public 案内可否の変更(顧客リポジトリ 顧客一覧, 監査の記録 監査) {
        this.顧客一覧 = 顧客一覧;
        this.監査 = 監査;
    }

    @Transactional
    public void 変える(顧客番号 番号, 案内可否 新しい値) {
        顧客一覧.顧客番号で探す(番号).orElseThrow(() -> new 業務ルール違反("顧客が見つかりません"));
        顧客一覧.案内可否を変える(番号, 新しい値);
        監査.記録する(監査操作.更新, new 記録の対象("顧客マスタ", 番号.値()), "案内可否を変更");
    }
}
