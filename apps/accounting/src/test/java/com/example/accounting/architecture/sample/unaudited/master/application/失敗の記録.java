package com.example.accounting.architecture.sample.unaudited.master.application;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 違反の見本。別のトランザクションで記録を変え、監査に残さない。 */
public class 失敗の記録 {

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void 数える() {
        // 見本なので、何もしない。
    }
}
