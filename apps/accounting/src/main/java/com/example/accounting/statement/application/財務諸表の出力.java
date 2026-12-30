package com.example.accounting.statement.application;

import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 財務諸表の出力。
 * 印刷や PDF で持ち出すたびに、誰が何を出力したかを残す（NFR-S-23）。記録できなければ、出力しない。
 */
@Service
public class 財務諸表の出力 {

    private final 監査ログ 監査;

    public 財務諸表の出力(監査ログ 監査) {
        this.監査 = 監査;
    }

    @Transactional
    public void 印刷を残す(String 帳票, String 指定, 操作者 操作者) {
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.出力, new 監査の対象(帳票, 指定)));
    }
}
