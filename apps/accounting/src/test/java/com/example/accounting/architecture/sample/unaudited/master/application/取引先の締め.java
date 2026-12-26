package com.example.accounting.architecture.sample.unaudited.master.application;

import org.springframework.transaction.annotation.Transactional;

/** 違反の見本。クラスに付けたトランザクションで、監査に残さない。 */
@Transactional
public class 取引先の締め {

    public void 締める() {
        // 見本なので、何もしない。
    }
}
