package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.初期パスワードの設定;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインIDの一覧;
import com.example.salesmanagement.security.domain.初期パスワード;
import com.example.salesmanagement.tour.MustSee;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 初期パスワードの起動時設定。
 *
 * <p>値は環境変数 {@code SALES_INITIAL_PASSWORDS_<ログインID>} で渡す。パスワードはリポジトリに置かない。
 * 開発環境だけは、値がなければ作ってログに出し、ログインの画面に入力しておく。
 * デモ環境のように入力を明示した環境では、渡された値も入力しておく。
 */
@MustSee(topic = MustSee.題材.認証, description = "パスワードの渡し方。環境変数で渡し、リポジトリに置かない。画面に入力しておくのは、許した環境だけ。")
@Component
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
        ログインIDの一覧 未設定 = 設定.設定する(this::渡された値);
        if (!未設定.無い() && LOG.isWarnEnabled()) {
            LOG.warn("初期パスワードが未設定の利用者があり、ログインできません: {}", 未設定.値());
        }
    }

    private Optional<初期パスワード> 渡された値(ログインID ログインID) {
        boolean 開発環境 = environment.getProperty("sales.initial-passwords-random", Boolean.class, false);
        String 値 = environment.getProperty("sales.initial-passwords." + ログインID.値());
        Optional<初期パスワード> パスワード = Optional.ofNullable(値)
                .map(渡された -> new 初期パスワード(ログインID, 渡された))
                .or(() -> 開発環境 ? Optional.of(作った値(ログインID)) : Optional.empty());
        // 公開する環境は、明示して許さない限り、パスワードを画面に出さない。
        boolean 渡した値も入力する =
                environment.getProperty("sales.login.prefill-given-password", Boolean.class, false);
        if ((開発環境 || 渡した値も入力する)
                && ログインID.値().equals(environment.getProperty("sales.login.prefill-login-id"))) {
            パスワード.ifPresent(設定する値 -> 入力済みの値.覚える(ログインID.値(), 設定する値.値()));
        }
        return パスワード;
    }

    private 初期パスワード 作った値(ログインID ログインID) {
        byte[] bytes = new byte[作る値のバイト数];
        random.nextBytes(bytes);
        String 値 = Base64.getUrlEncoder().encodeToString(bytes);
        if (LOG.isInfoEnabled()) {
            LOG.info("開発環境の初期パスワード: {} = {}", ログインID.値(), 値);
        }
        return new 初期パスワード(ログインID, 値);
    }
}
