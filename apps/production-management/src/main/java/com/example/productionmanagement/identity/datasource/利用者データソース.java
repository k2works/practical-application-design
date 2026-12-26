package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.パスワードハッシュ;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.ログインの失敗;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import com.example.productionmanagement.identity.domain.利用者状態;
import com.example.productionmanagement.identity.domain.役割;
import com.example.productionmanagement.identity.domain.役割の集まり;
import java.util.Optional;
import java.util.stream.Collectors;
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
        return Optional.ofNullable(mapper.利用者を探す(ログインID.値())).map(this::組み立てる);
    }

    @Override
    public Optional<利用者> 押さえて探す(ログインID ログインID) {
        return Optional.ofNullable(mapper.押さえて探す(ログインID.値())).map(this::組み立てる);
    }

    @Override
    public void 失敗を残す(ログインID ログインID, ログインの失敗 失敗) {
        mapper.失敗を残す(ログインID.値(), 失敗.回数(), 失敗.ロック日時());
    }

    private 利用者 組み立てる(利用者の行 行) {
        ログインID ログインID = new ログインID(行.ログインID());
        return new 利用者(
                ログインID,
                行.利用者名(),
                new パスワードハッシュ(行.パスワードハッシュ()),
                利用者状態.valueOf(行.利用者状態()),
                役割を読む(ログインID),
                new ログインの失敗(行.連続失敗回数(), 行.ロック日時()),
                行.仮パスワード(),
                行.共用端末());
    }

    private 役割の集まり 役割を読む(ログインID ログインID) {
        return new 役割の集まり(mapper.役割を探す(ログインID.値()).stream().map(役割::valueOf).collect(Collectors.toSet()));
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
