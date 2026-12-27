package com.example.accounting.journal.presentation;

import com.example.accounting.master.application.勘定科目の登録;
import com.example.accounting.master.application.取引先の登録;
import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * デモのマスタの登録。
 * デモの勘定科目と取引先を、画面からの登録と同じ処理で残す。
 */
@Component
@Profile("demo")
class デモのマスタの登録 {

    private final 勘定科目の登録 科目の登録;
    private final 取引先の登録 相手の登録;

    デモのマスタの登録(勘定科目の登録 科目の登録, 取引先の登録 相手の登録) {
        this.科目の登録 = 科目の登録;
        this.相手の登録 = 相手の登録;
    }

    void 科目を登録する(デモの業務データ.科目 科目, 操作者 操作者) {
        科目の登録.登録する(勘定科目.新しく作る(
                new 勘定科目コード(科目.コード()), new 勘定科目名(科目.名称()),
                new 科目の分類(科目.区分(), 科目.費用の区分()), 表示順.コードと同じ(new 勘定科目コード(科目.コード())))
                .取引先の要否(デモの業務データ.取引先が必須(科目.コード())), 操作者);
    }

    void 取引先を登録する(デモの業務データ.相手先 相手, 操作者 操作者) {
        相手の登録.登録する(new 取引先(new 取引先コード(相手.コード()), new マスタ名(相手.名称()), 相手.区分(),
                Optional.empty(), true), 操作者);
    }
}
