package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.設備の内容;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 設備の内容を変え、無効にし、再開する（US-04）。変更の前後の値は、DB が変更履歴に残す。 */
@Service
public class 設備の変更 {

    private final 設備リポジトリ 保管庫;
    private final Clock 時計;

    public 設備の変更(設備リポジトリ 保管庫, Clock 時計) {
        this.保管庫 = 保管庫;
        this.時計 = 時計;
    }

    @Transactional
    public void 変更する(設備コード コード, 設備の内容 内容, int 開いたときの版) {
        if (!保管庫.内容を変える(コード, 内容, 開いたときの版)) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめて、もう一度入力してください");
        }
    }

    /** すでに割り当ててあるロットの工程は、そのまま進められる。 */
    @Transactional
    public void 停止する(設備コード コード) {
        保管庫.停止する(コード, LocalDate.now(時計));
    }

    @Transactional
    public void 再開する(設備コード コード) {
        保管庫.再開する(コード);
    }
}
