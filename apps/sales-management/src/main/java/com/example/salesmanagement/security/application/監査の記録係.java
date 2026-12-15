package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.security.domain.監査記録リポジトリ;
import com.example.salesmanagement.security.domain.記録の結果;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 監査ログへの追記を進行する。業務のトランザクションとは分けて書く。
 */
@MustSee(topic = MustSee.題材.監査, description = "業務がコミットした後に、別のトランザクションで書く。記録に失敗しても業務は止めない（NFR-A-21）。")
@Service
public class 監査の記録係 implements 監査の記録 {

    private static final Logger LOG = LoggerFactory.getLogger(監査の記録係.class);

    private final 監査記録リポジトリ 保管庫;
    private final 操作者の提供 操作者;
    private final Clock 時計;
    private final TransactionTemplate 別のトランザクション;

    public 監査の記録係(監査記録リポジトリ 保管庫, 操作者の提供 操作者, Clock 時計, PlatformTransactionManager 管理) {
        this.保管庫 = 保管庫;
        this.操作者 = 操作者;
        this.時計 = 時計;
        this.別のトランザクション = new TransactionTemplate(管理);
        this.別のトランザクション.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void 記録する(監査操作 操作, 記録の対象 対象, String 備考) {
        残す(new 監査記録(
                操作者.ログインID(), 操作, 記録の結果.成功, 対象, LocalDateTime.now(時計), 備考));
    }

    /** ログインのように、操作した利用者が認証の情報にない場合。 */
    public void 残す(監査記録 記録) {
        コミットの後で書く(記録);
    }

    private void コミットの後で書く(監査記録 記録) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            書く(記録);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                書く(記録);
            }
        });
    }

    /**
     * 記録の失敗で業務を止めない（NFR-A-21）。コミットの後に書くため、何が起きても外へ出さない。
     * 失敗はエラーのログで検知する。
     */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    private void 書く(監査記録 記録) {
        try {
            別のトランザクション.executeWithoutResult(状態 -> {
                if (保管庫.監査対象の設定を読む().記録するか(記録.操作())) {
                    保管庫.記録する(記録);
                }
            });
        } catch (RuntimeException 失敗) {
            if (LOG.isErrorEnabled()) {
                LOG.error("監査ログの記録に失敗しました。操作={}", 記録.操作(), 失敗);
            }
        }
    }
}
