package com.example.accounting.architecture.sample.unaudited.master.application;

import org.springframework.transaction.annotation.Transactional;

/** 違反の見本。記録を変えるのに、監査に残さない。 */
public class 取引先の登録 {

    @Transactional
    public void 登録する() {
        // 見本なので、何もしない。
    }
}
