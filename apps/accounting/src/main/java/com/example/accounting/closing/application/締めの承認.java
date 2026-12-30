package com.example.accounting.closing.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.ledger.application.残高の確定;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.period.domain.差し戻しの理由;
import com.example.accounting.period.domain.締め操作;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 締めの承認と差し戻し（UC-15、US-18）。
 * 承認では、状態の変更、残高の確定、履歴と監査の記録を、1 つのトランザクションで行う。
 */
@Service
@Transactional
public class 締めの承認 {

    private final 会計期間リポジトリ 期間の記録;
    private final 下書きリポジトリ 下書きの記録;
    private final 残高の確定 残高;
    private final 締めの記録 記録;

    public 締めの承認(会計期間リポジトリ 期間の記録, 下書きリポジトリ 下書きの記録, 残高の確定 残高, 締めの記録 記録) {
        this.期間の記録 = 期間の記録;
        this.下書きの記録 = 下書きの記録;
        this.残高 = 残高;
        this.記録 = 記録;
    }

    public void 承認する(会計期間ID 番号, 操作者 操作者) {
        会計期間 対象 = 記録.押さえる(番号);
        会計期間 締めた期間 = 対象.締めを承認する(締めの照会.条件(対象, 期間の記録.すべての期間(), 下書きの記録));
        残高.確定する(番号, 操作者);
        記録.残す(締めた期間, 締め操作.承認, Optional.empty(), 操作者);
    }

    public void 差し戻す(会計期間ID 番号, 差し戻しの理由 理由, 操作者 操作者) {
        記録.残す(記録.押さえる(番号).締めを差し戻す(), 締め操作.差し戻し, Optional.of(理由), 操作者);
    }
}
