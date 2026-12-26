package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 設備を工程に紐づけて登録する（US-04）。 */
@Service
public class 設備の登録 {

    private final 設備リポジトリ 保管庫;
    private final 工程リポジトリ 工程の保管庫;

    public 設備の登録(設備リポジトリ 保管庫, 工程リポジトリ 工程の保管庫) {
        this.保管庫 = 保管庫;
        this.工程の保管庫 = 工程の保管庫;
    }

    @Transactional
    public void 登録する(設備 設備) {
        if (!工程の保管庫.すべての工程().含む(設備.内容().工程())) {
            throw new 業務ルール違反("工程を選んでください");
        }
        if (!保管庫.登録する(設備)) {
            throw new 業務ルール違反("設備コード " + 設備.コード().値() + " は、すでに使われています");
        }
    }
}
