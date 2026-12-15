package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.ログインの記録;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import java.util.Objects;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * 認証の結果を、ログインの記録へ渡す。
 */
@MustSee(topic = MustSee.題材.監査, description = "ログインの成功と失敗が記録に入る場所。認証の出来事を受けて、ログインの記録へ渡す。")
@Component
public class ログインの結果の受け付け {

    private final ログインの記録 記録;

    public ログインの結果の受け付け(ログインの記録 記録) {
        this.記録 = 記録;
    }

    @EventListener
    void 成功(AuthenticationSuccessEvent イベント) {
        記録.成功した(new ログインID(イベント.getAuthentication().getName()));
    }

    @EventListener
    void 失敗(AbstractAuthenticationFailureEvent イベント) {
        String 入力されたID = Objects.requireNonNull(イベント.getAuthentication().getName());
        if (イベント instanceof AuthenticationFailureBadCredentialsEvent) {
            記録.パスワードを間違えた(new ログインID(入力されたID));
            return;
        }
        記録.断った(入力されたID, イベント.getException() instanceof LockedException ? "ロック中" : "利用できない利用者");
    }
}
