package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.パスワードハッシュ;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.ログインの失敗;
import com.example.productionmanagement.identity.domain.保存したパスワード;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者の内容;
import com.example.productionmanagement.identity.domain.利用者の版;
import com.example.productionmanagement.identity.domain.利用者名;
import com.example.productionmanagement.identity.domain.利用者状態;
import com.example.productionmanagement.identity.domain.役割;
import com.example.productionmanagement.identity.domain.役割の集まり;
import com.example.productionmanagement.identity.domain.部門コード;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** 行から利用者を組み立てる。 */
final class 利用者の組み立て {

    private 利用者の組み立て() {
    }

    static 利用者 組み立てる(利用者の行 行) {
        return new 利用者(
                new ログインID(行.ログインID()),
                new 利用者の内容(
                        new 利用者名(行.利用者名()), new 部門コード(行.部門コード()), 役割を読む(行.役割()), 行.共用端末()),
                new 保存したパスワード(new パスワードハッシュ(行.パスワードハッシュ()), 行.仮パスワード()),
                利用者状態.valueOf(行.利用者状態()),
                new ログインの失敗(行.連続失敗回数(), 行.ロック日時()),
                new 利用者の版(行.バージョン(), 行.ログインの版()));
    }

    /** SQL で「,」でつないだ役割。役割がなければ空の文字列。 */
    private static 役割の集まり 役割を読む(String 値) {
        return new 役割の集まり(Stream.of(値.split(",")).filter(一つ -> !一つ.isEmpty())
                .map(役割::valueOf).collect(Collectors.toSet()));
    }
}
