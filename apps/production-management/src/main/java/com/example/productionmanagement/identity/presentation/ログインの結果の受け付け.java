package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.ログインの記録;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationEvent;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/** 認証の結果を、ログインの記録へ渡す。 */
@Component
public class ログインの結果の受け付け {

    private static final Logger LOG = LoggerFactory.getLogger(ログインの結果の受け付け.class);

    private final ログインの記録 記録;

    public ログインの結果の受け付け(ログインの記録 記録) {
        this.記録 = 記録;
    }

    @EventListener
    void 成功(AuthenticationSuccessEvent イベント) {
        渡す(イベント, 記録::成功した);
    }

    @EventListener
    void 失敗(AuthenticationFailureBadCredentialsEvent イベント) {
        渡す(イベント, 記録::失敗した);
    }

    /** 記録の失敗でログインを止めない（NFR-A-21）。失敗は、エラーのログで検知する。 */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    private void 渡す(AbstractAuthenticationEvent イベント, Consumer<String> 記録する) {
        try {
            記録する.accept(イベント.getAuthentication().getName());
        } catch (RuntimeException 例外) {
            LOG.error("監査ログの記録に失敗しました", 例外);
        }
    }
}
