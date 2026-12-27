package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.shared.監視の記録;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.identity.application.ログインの制限;
import com.example.productionmanagement.identity.application.ログインの記録;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/** 認証の結果を、失敗の数え方とログインの記録へ渡す。 */
@Component
public class ログインの結果の受け付け {

    private static final Logger LOG = LoggerFactory.getLogger(ログインの結果の受け付け.class);

    private final ログインの制限 制限;
    private final ログインの記録 記録;
    private final 監視の記録 監視;

    public ログインの結果の受け付け(ログインの制限 制限, ログインの記録 記録, 監視の記録 監視) {
        this.制限 = 制限;
        this.記録 = 記録;
        this.監視 = 監視;
    }

    @EventListener
    void 成功(AuthenticationSuccessEvent イベント) {
        String 入力 = イベント.getAuthentication().getName();
        制限.成功した(入力);
        渡す(() -> 記録.成功した(入力));
    }

    @EventListener
    void 失敗(AuthenticationFailureBadCredentialsEvent イベント) {
        String 入力 = イベント.getAuthentication().getName();
        String 理由 = 制限.失敗した(入力);
        監視.残す(監視の出来事.LOGIN_FAILURE);
        渡す(() -> 記録.失敗した(入力, 理由));
    }

    /** 記録の失敗でログインを止めない（NFR-A-21）。失敗は、エラーのログで検知する。 */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    private void 渡す(Runnable 記録する) {
        try {
            記録する.run();
        } catch (RuntimeException 例外) {
            LOG.error("監査ログの記録に失敗しました", 例外);
            監視.残す(監視の出来事.AUDIT_FAILURE);
        }
    }
}
