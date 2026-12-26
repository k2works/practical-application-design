package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.application.初期パスワードの設定;
import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.ログインID;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** 最初の管理者と、デモの利用者のパスワードを、環境変数の値から設定する（データモデル 9.6）。値はログに出さない。 */
@Component
public class 初期パスワードの起動時設定 implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(初期パスワードの起動時設定.class);

    private final 初期パスワードの設定 設定;
    private final String 渡された値;
    private final boolean 仮である;
    private final デモの利用者 デモの利用者;

    public 初期パスワードの起動時設定(
            初期パスワードの設定 設定,
            @Value("${prodmgmt.initial-password.admin:}") String 渡された値,
            @Value("${prodmgmt.initial-password.temporary:true}") boolean 仮である,
            デモの利用者 デモの利用者) {
        this.設定 = 設定;
        this.渡された値 = 渡された値;
        this.仮である = 仮である;
        this.デモの利用者 = デモの利用者;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<ログインID> 未設定 = デモの利用者.管理者と一緒に().filter(設定::未設定である).toList();
        if (未設定.isEmpty()) {
            return;
        }
        if (渡された値.isBlank()) {
            LOG.warn("管理者のパスワードが未設定で、ログインできません。環境変数 PRODMGMT_INITIAL_PASSWORD_ADMIN で渡してください。");
            return;
        }
        未設定.forEach(利用者 -> 設定.設定する(利用者, new パスワード(利用者, 渡された値), 仮である));
    }
}
