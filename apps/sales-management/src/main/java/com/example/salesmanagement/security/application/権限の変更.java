package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割操作権限;
import com.example.salesmanagement.security.domain.操作の集まり;
import com.example.salesmanagement.security.domain.権限設定リポジトリ;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 役割に許す操作の変更を進行する（US-24）。
 */
@Service
public class 権限の変更 {

    private final 権限設定リポジトリ 権限設定;
    private final 監査の記録 監査;

    public 権限の変更(権限設定リポジトリ 権限設定, 監査の記録 監査) {
        this.権限設定 = 権限設定;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 役割操作権限 対応を見る() {
        return 権限設定.役割操作権限を読む();
    }

    @Transactional
    public void 変える(役割 役割, 操作の集まり 許す操作) {
        役割操作権限 変更前 = 権限設定.役割操作権限を読む();
        役割操作権限 変更後 = 変更前.置き換える(役割, 許す操作);
        if (変更後.equals(変更前)) {
            return;
        }
        権限設定.役割の操作を残す(役割, 許す操作);
        監査.記録する(監査操作.権限変更, new 記録の対象("役割操作権限", 役割.名称()),
                役割.名称() + ": " + 変更前.操作(役割).表示() + " → " + 許す操作.表示());
    }
}
