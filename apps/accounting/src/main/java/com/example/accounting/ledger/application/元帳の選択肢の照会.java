package com.example.accounting.ledger.application;

import com.example.accounting.master.domain.取引先の一覧;
import com.example.accounting.master.domain.取引先リポジトリ;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.master.domain.製品の一覧;
import com.example.accounting.master.domain.製品リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 元帳の選択肢の照会。
 * 過去の仕訳も見るので、無効にした科目・取引先・製品も返す。
 */
@Service
public class 元帳の選択肢の照会 {

    private final 勘定科目リポジトリ 科目の記録;
    private final 取引先リポジトリ 取引先の記録;
    private final 製品リポジトリ 製品の記録;

    public 元帳の選択肢の照会(勘定科目リポジトリ 科目の記録, 取引先リポジトリ 取引先の記録, 製品リポジトリ 製品の記録) {
        this.科目の記録 = 科目の記録;
        this.取引先の記録 = 取引先の記録;
        this.製品の記録 = 製品の記録;
    }

    @Transactional(readOnly = true)
    public 勘定科目の一覧 すべての科目() {
        return 科目の記録.すべての科目();
    }

    @Transactional(readOnly = true)
    public 取引先の一覧 すべての取引先() {
        return 取引先の記録.すべての取引先();
    }

    @Transactional(readOnly = true)
    public 製品の一覧 すべての製品() {
        return 製品の記録.すべての製品();
    }
}
