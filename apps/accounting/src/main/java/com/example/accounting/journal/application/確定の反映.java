package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 確定の反映。
 * 確定した仕訳を残高へ渡し、監査に残す。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 確定の反映 {

    private final 確定仕訳の受け手 受け手;
    private final 期首残高の受け手 期首の受け手;
    private final 監査ログ 監査;

    public 確定の反映(確定仕訳の受け手 受け手, 期首残高の受け手 期首の受け手, 監査ログ 監査) {
        this.受け手 = 受け手;
        this.期首の受け手 = 期首の受け手;
        this.監査 = 監査;
    }

    public void 反映する(確定仕訳 仕訳, 操作者 操作者) {
        受け手.受け取る(仕訳, 操作者);
        監査に残す(仕訳, 操作者);
    }

    public void 期首残高を反映する(確定仕訳 仕訳, 操作者 操作者) {
        期首の受け手.期首残高を受け取る(仕訳, 操作者);
        監査に残す(仕訳, 操作者);
    }

    private void 監査に残す(確定仕訳 仕訳, 操作者 操作者) {
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.確定, new 監査の対象("仕訳", 仕訳.通し番号().値())));
    }
}
