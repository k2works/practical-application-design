package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.shared.監視の記録;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.入力されたログインID;
import com.example.productionmanagement.identity.domain.監査操作;
import com.example.productionmanagement.identity.domain.監査記録;
import com.example.productionmanagement.identity.domain.監査記録リポジトリ;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import java.time.Clock;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** 業務の保存が終わった後に、監査ログを書く。 */
@Service
public class 業務の監査 implements 監査の記録 {

    private static final Logger LOG = LoggerFactory.getLogger(業務の監査.class);

    private final 監査記録リポジトリ 保管庫;
    private final 操作者の提供 操作者;
    private final Clock 時計;
    private final 監視の記録 監視;

    public 業務の監査(監査記録リポジトリ 保管庫, 操作者の提供 操作者, Clock 時計, 監視の記録 監視) {
        this.保管庫 = 保管庫;
        this.操作者 = 操作者;
        this.時計 = 時計;
        this.監視 = 監視;
    }

    @Override
    public void 確定した(監査の対象 対象, String 備考) {
        保存の後に書く(監査記録.確定に成功(
                new 入力されたログインID(操作者.ログインID()), 対象, LocalDateTime.now(時計), 備考));
    }

    @Override
    public void 訂正した(監査の対象 対象, String 備考) {
        保存の後に書く(監査記録.訂正に成功(
                new 入力されたログインID(操作者.ログインID()), 対象, LocalDateTime.now(時計), 備考));
    }

    @Override
    public void 取り消した(監査の対象 対象, String 備考) {
        保存の後に書く(監査記録.取消に成功(
                new 入力されたログインID(操作者.ログインID()), 対象, LocalDateTime.now(時計), 備考));
    }

    /** 業務の保存がないので、すぐに書く。 */
    public void 拒否した(String 要求) {
        書く(監査記録.拒否(new 入力されたログインID(操作者.ログインID()), LocalDateTime.now(時計), 要求));
    }

    void 利用者を操作した(ログインID 対象, 監査操作 操作, String 備考) {
        保存の後に書く(監査記録.利用者を操作(
                new 入力されたログインID(操作者.ログインID()), LocalDateTime.now(時計), 対象, 操作).備考を付ける(備考));
    }

    private void 保存の後に書く(監査記録 記録) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                書く(記録);
            }
        });
    }

    /** 失敗は、エラーのログで検知する。後で補えるように、記録の内容も残す。 */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    private void 書く(監査記録 記録) {
        try {
            保管庫.記録する(記録);
        } catch (RuntimeException 例外) {
            LOG.error("監査ログの記録に失敗しました: {}", 記録, 例外);
            監視.残す(監視の出来事.AUDIT_FAILURE);
        }
    }
}
