package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.初期パスワードの設定;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.初期パスワード;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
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
 * 開発環境だけは、値がなければ作ってログに出す。
 */
@Component
public class 初期パスワードの起動時設定 implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(初期パスワードの起動時設定.class);
    private static final int 作る値のバイト数 = 12;

    private final 初期パスワードの設定 設定;
    private final Environment environment;
    private final SecureRandom random = new SecureRandom();

    public 初期パスワードの起動時設定(初期パスワードの設定 設定, Environment environment) {
        this.設定 = 設定;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<ログインID> 未設定 = 設定.設定する(this::渡された値);
        if (!未設定.isEmpty() && LOG.isWarnEnabled()) {
            LOG.warn("初期パスワードが未設定の利用者があり、ログインできません: {}", 未設定);
        }
    }

    private Optional<初期パスワード> 渡された値(ログインID ログインID) {
        String 値 = environment.getProperty("sales.initial-passwords." + ログインID.値());
        if (値 != null) {
            return Optional.of(new 初期パスワード(ログインID, 値));
        }
        if (environment.getProperty("sales.initial-passwords-random", Boolean.class, false)) {
            return Optional.of(作った値(ログインID));
        }
        return Optional.empty();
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
