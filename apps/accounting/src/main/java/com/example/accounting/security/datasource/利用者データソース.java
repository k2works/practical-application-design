package com.example.accounting.security.datasource;

import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.ログインIDの一覧;
import com.example.accounting.security.domain.ログインの失敗;
import com.example.accounting.security.domain.利用の状態;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.security.domain.利用者リポジトリ;
import com.example.accounting.security.domain.利用者状態;
import com.example.accounting.security.domain.役割;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 利用者のデータソース。
 */
@Repository
public class 利用者データソース implements 利用者リポジトリ {

    private final 利用者Mapper mapper;

    public 利用者データソース(利用者Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<利用者> 利用者を探す(ログインID ログインID) {
        return Optional.ofNullable(mapper.利用者を探す(ログインID.値())).map(利用者データソース::利用者にする);
    }

    @Override
    public Optional<利用者> 変えるために探す(ログインID ログインID) {
        return Optional.ofNullable(mapper.変えるために探す(ログインID.値())).map(利用者データソース::利用者にする);
    }

    @Override
    public void ログインの失敗を残す(ログインID ログインID, ログインの失敗 失敗) {
        mapper.ログインの失敗を更新する(ログインID.値(), 失敗.回数(), 失敗.ロック日時().orElse(null));
    }

    private static 利用者 利用者にする(利用者の行 行) {
        return new 利用者(
                new ログインID(行.ログインID()),
                new パスワードハッシュ(行.パスワードハッシュ()),
                new 利用の状態(利用者状態.valueOf(行.利用者状態()), 行.初回設定済()),
                new ログインの失敗(行.連続失敗回数(), Optional.ofNullable(行.ロック日時())),
                役割.名称から(行.役割()));
    }

    @Override
    public ログインIDの一覧 パスワード未設定の利用者() {
        return new ログインIDの一覧(mapper.パスワード未設定のログインID().stream().map(ログインID::new).toList());
    }

    @Override
    public void 初期パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ, boolean 初回の変更を求める) {
        mapper.パスワードハッシュを更新する(ログインID.値(), ハッシュ.値(), !初回の変更を求める);
    }
}
