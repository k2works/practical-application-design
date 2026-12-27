package com.example.accounting.master.application;

import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先の一覧;
import com.example.accounting.master.domain.取引先リポジトリ;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 取引先の登録。
 */
@Service
public class 取引先の登録 {

    private final 取引先リポジトリ 取引先の記録;
    private final 監査ログ 監査;

    public 取引先の登録(取引先リポジトリ 取引先の記録, 監査ログ 監査) {
        this.取引先の記録 = 取引先の記録;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 取引先の一覧 一覧を見る() {
        return 取引先の記録.すべての取引先();
    }

    @Transactional
    public void 登録する(取引先 相手, 操作者 操作者) {
        取引先の記録.新しい取引先を残す(相手, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.登録,
                new 監査の対象("取引先マスタ", 相手.コード().値()), 変更の前後.新しく作った(相手.記録の内容())));
    }
}
