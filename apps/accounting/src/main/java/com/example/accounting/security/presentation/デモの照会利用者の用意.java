package com.example.accounting.security.presentation;

import com.example.accounting.security.application.パスワードの設定;
import com.example.accounting.security.application.利用者の管理;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者の情報;
import com.example.accounting.security.domain.役割;
import com.example.accounting.shared.操作者;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * デモの照会利用者の用意。
 * 公開するデモで役割の違いを試せるように、照会だけの税理士と社長を登録し、ログインの画面に入力しておく。
 * パスワードは起動のたびに作り、記録にもログにも残さない。
 */
@Component
@Profile("demo")
public class デモの照会利用者の用意 implements ApplicationRunner {

    private static final 操作者 責任者 = new 操作者("sekinin");

    private final 利用者の管理 管理;
    private final パスワードの設定 設定;
    private final ログインの入力済みの値 入力済みの値;

    public デモの照会利用者の用意(利用者の管理 管理, パスワードの設定 設定, ログインの入力済みの値 入力済みの値) {
        this.管理 = 管理;
        this.設定 = 設定;
        this.入力済みの値 = 入力済みの値;
    }

    @Override
    public void run(ApplicationArguments args) {
        用意する("zeirishi", "見本の税理士", 役割.税理士);
        用意する("shacho", "見本の社長", 役割.社長);
    }

    private void 用意する(String 利用者ID, String 氏名, 役割 役割) {
        ログインID ログインID = new ログインID(利用者ID);
        if (管理.一覧を見る().値().stream().anyMatch(利用者 -> 利用者.情報().ログインID().equals(ログインID))) {
            return;
        }
        管理.登録する(利用者の情報.入力から(利用者ID, 氏名, "", 役割), 責任者);
        String パスワード = UUID.randomUUID().toString();
        設定.決める(ログインID, パスワード);
        入力済みの値.覚える(利用者ID, パスワード);
    }
}
