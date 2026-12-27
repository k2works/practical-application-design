package com.example.accounting.security.presentation;

import com.example.accounting.security.application.初期パスワードの設定;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.ログインIDの一覧;
import com.example.accounting.security.domain.初期パスワード;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 初期パスワードの起動時設定。
 *
 * <p>値は環境変数 {@code ACCOUNTING_INITIAL_PASSWORDS_<ログインID>} で渡す。パスワードはリポジトリに置かない。
 * 開発環境だけは、値がなければ作ってログに出し、ログインの画面に入力しておく。
 * デモ環境のように入力を明示した環境では、渡された値も入力しておく。
 */
@Component
// ログインの画面に最初に入力しておく利用者を、ほかの用意より先に覚える。
@Order(Ordered.HIGHEST_PRECEDENCE)
public class 初期パスワードの起動時設定 implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(初期パスワードの起動時設定.class);
    private static final int 作る値のバイト数 = 12;

    private final 初期パスワードの設定 設定;
    private final Environment environment;
    private final ログインの入力済みの値 入力済みの値;
    private final SecureRandom random = new SecureRandom();

    public 初期パスワードの起動時設定(
            初期パスワードの設定 設定, Environment environment, ログインの入力済みの値 入力済みの値) {
        this.設定 = 設定;
        this.environment = environment;
        this.入力済みの値 = 入力済みの値;
    }

    @Override
    public void run(ApplicationArguments args) {
        ログインIDの一覧 未設定 = 設定.設定する(this::渡された値, 初回の変更を求める());
        if (!未設定.空である() && LOG.isWarnEnabled()) {
            LOG.warn("初期パスワードが未設定の利用者があり、ログインできません: {}", 未設定.値());
        }
    }

    /** 開発とデモの環境のほかは、初期パスワードのまま使い続けさせない。 */
    private boolean 初回の変更を求める() {
        return environment.getProperty("accounting.initial-passwords-require-change", Boolean.class, true);
    }

    private Optional<初期パスワード> 渡された値(ログインID ログインID) {
        String 値 = environment.getProperty("accounting.initial-passwords." + ログインID.値());
        if (値 != null) {
            return Optional.of(渡した値(ログインID, 値));
        }
        if (有効である("accounting.initial-passwords-random")) {
            return Optional.of(作った値(ログインID));
        }
        return Optional.empty();
    }

    private 初期パスワード 渡した値(ログインID ログインID, String 値) {
        if (有効である("accounting.login.prefill-given-password")) {
            画面に入力しておく(ログインID, 値);
        }
        return new 初期パスワード(ログインID, 値);
    }

    private 初期パスワード 作った値(ログインID ログインID) {
        byte[] bytes = new byte[作る値のバイト数];
        random.nextBytes(bytes);
        String 値 = Base64.getUrlEncoder().encodeToString(bytes);
        if (LOG.isInfoEnabled()) {
            LOG.info("開発環境の初期パスワード: {} = {}", ログインID.値(), 値);
        }
        画面に入力しておく(ログインID, 値);
        return new 初期パスワード(ログインID, 値);
    }

    private void 画面に入力しておく(ログインID ログインID, String 値) {
        if (ログインID.値().equals(environment.getProperty("accounting.login.prefill-login-id"))) {
            入力済みの値.覚える(ログインID.値(), 値);
        }
    }

    /** 公開する環境は、明示して許さない限り、パスワードを画面に出さない。 */
    private boolean 有効である(String 設定の名前) {
        return environment.getProperty(設定の名前, Boolean.class, false);
    }
}
