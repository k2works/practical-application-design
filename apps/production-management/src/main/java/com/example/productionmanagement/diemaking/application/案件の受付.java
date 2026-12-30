package com.example.productionmanagement.diemaking.application;

import com.example.productionmanagement.diemaking.domain.案件の内容;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.diemaking.domain.金型案件;
import com.example.productionmanagement.diemaking.domain.金型案件リポジトリ;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 金型製作案件を受け付ける（US-46）。 */
@Service
public class 案件の受付 {

    private final 金型案件リポジトリ 保管庫;
    private final 顧客リポジトリ 顧客の保管庫;
    private final 採番 番号;

    public 案件の受付(金型案件リポジトリ 保管庫, 顧客リポジトリ 顧客の保管庫, 採番 番号) {
        this.保管庫 = 保管庫;
        this.顧客の保管庫 = 顧客の保管庫;
        this.番号 = 番号;
    }

    @Transactional(readOnly = true)
    public 顧客一覧 顧客() {
        return 顧客の保管庫.すべての顧客();
    }

    @Transactional
    public 案件番号 受け付ける(案件の内容 内容) {
        if (顧客の保管庫.すべての顧客().値().stream().noneMatch(顧客 -> 顧客.コード().equals(内容.発注元()))) {
            throw new 業務ルール違反("発注元を選んでください");
        }
        案件番号 新しい番号 = new 案件番号(番号.発番する("DIE_CASE", 内容.納期().受領日()));
        保管庫.受け付ける(金型案件.受け付ける(新しい番号, 内容));
        return 新しい番号;
    }
}
