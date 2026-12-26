package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受注の登録で選べる顧客と製品の照会。 */
@Service
public class 受注の候補の照会 {

    private final 顧客リポジトリ 顧客の保管庫;
    private final 製品リポジトリ 製品の保管庫;

    public 受注の候補の照会(顧客リポジトリ 顧客の保管庫, 製品リポジトリ 製品の保管庫) {
        this.顧客の保管庫 = 顧客の保管庫;
        this.製品の保管庫 = 製品の保管庫;
    }

    /** 週次発注の顧客は、発注ファイルから取り込む（Bolt 6）。 */
    @Transactional(readOnly = true)
    public 顧客一覧 顧客() {
        return 顧客の保管庫.すべての顧客().発注方式で絞る(発注方式.月次依頼);
    }

    /** 無効にした製品では、新しく受注しない。 */
    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品().使える製品();
    }
}
