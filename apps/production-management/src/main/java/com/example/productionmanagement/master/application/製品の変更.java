package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品の内容を変え、無効にし、再開する（US-01）。変更の前後の値は、DB が変更履歴に残す。 */
@Service
public class 製品の変更 {

    private final 製品リポジトリ 保管庫;
    private final Clock 時計;

    public 製品の変更(製品リポジトリ 保管庫, Clock 時計) {
        this.保管庫 = 保管庫;
        this.時計 = 時計;
    }

    @Transactional
    public void 変更する(製品コード コード, 製品の内容 内容, int 開いたときの版) {
        if (!保管庫.内容を変える(コード, 内容, 開いたときの版)) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめて、もう一度入力してください");
        }
    }

    /** 受けてある受注と作ってあるロットは、そのまま進められる。 */
    @Transactional
    public void 停止する(製品コード コード) {
        保管庫.停止する(コード, LocalDate.now(時計));
    }

    @Transactional
    public void 再開する(製品コード コード) {
        保管庫.再開する(コード);
    }
}
