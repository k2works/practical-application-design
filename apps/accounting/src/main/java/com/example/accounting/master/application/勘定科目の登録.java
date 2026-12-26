package com.example.accounting.master.application;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 勘定科目の登録。
 */
@Service
public class 勘定科目の登録 {

    private final 勘定科目リポジトリ 科目の記録;
    private final 監査ログ 監査;

    public 勘定科目の登録(勘定科目リポジトリ 科目の記録, 監査ログ 監査) {
        this.科目の記録 = 科目の記録;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 勘定科目の一覧 一覧を見る() {
        return 科目の記録.すべての科目();
    }

    @Transactional
    public void 登録する(勘定科目 科目, 操作者 操作者) {
        科目の記録.新しい科目を残す(科目, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.登録,
                new 監査の対象("勘定科目マスタ", 科目.コード().値()), 変更の前後.新しく作った(科目.記録の内容())));
    }
}
