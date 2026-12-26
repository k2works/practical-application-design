package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.パスワードハッシュ;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.ログインの失敗;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** 利用者のデータソース。 */
@Repository
public class 利用者データソース implements 利用者リポジトリ {

    private final 利用者Mapper mapper;

    public 利用者データソース(利用者Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<利用者> 利用者を探す(ログインID ログインID) {
        return Optional.ofNullable(mapper.利用者を探す(ログインID.値())).map(利用者の組み立て::組み立てる);
    }

    @Override
    public Optional<利用者> 押さえて探す(ログインID ログインID) {
        return Optional.ofNullable(mapper.押さえて探す(ログインID.値())).map(利用者の組み立て::組み立てる);
    }

    @Override
    public void 失敗を残す(ログインID ログインID, ログインの失敗 失敗) {
        mapper.失敗を残す(ログインID.値(), 失敗.回数(), 失敗.ロック日時());
    }

    @Override
    public void 初期パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ, boolean 仮である) {
        mapper.初期パスワードを残す(ログインID.値(), ハッシュ.値(), 仮である);
    }

    @Override
    public void パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
        mapper.パスワードを残す(ログインID.値(), ハッシュ.値());
    }
}
