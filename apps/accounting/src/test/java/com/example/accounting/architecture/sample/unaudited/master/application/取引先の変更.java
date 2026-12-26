package com.example.accounting.architecture.sample.unaudited.master.application;

import com.example.accounting.architecture.sample.unaudited.shared.監査ログ;
import org.springframework.transaction.annotation.Transactional;

/** 違反の見本。監査を使うクラスでも、残さない操作がある。 */
public class 取引先の変更 {

    private final 監査ログ 監査;

    public 取引先の変更(監査ログ 監査) {
        this.監査 = 監査;
    }

    @Transactional
    public void 変更する() {
        監査.残す();
    }

    @Transactional
    public void 無効にする() {
        // 見本なので、何もしない。
    }
}
