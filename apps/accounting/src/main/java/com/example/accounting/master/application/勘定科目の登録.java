package com.example.accounting.master.application;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.shared.操作者;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 勘定科目の登録。
 */
@Service
public class 勘定科目の登録 {

    private final 勘定科目リポジトリ 科目の記録;

    public 勘定科目の登録(勘定科目リポジトリ 科目の記録) {
        this.科目の記録 = 科目の記録;
    }

    @Transactional(readOnly = true)
    public 勘定科目の一覧 一覧を見る() {
        return 科目の記録.すべての科目();
    }

    @Transactional
    public void 登録する(勘定科目 科目, 操作者 操作者) {
        科目の記録.新しい科目を残す(科目, 操作者);
    }
}
