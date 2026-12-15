package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.パスワードハッシュ;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインIDの一覧;
import com.example.salesmanagement.security.domain.ログインの失敗;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import com.example.salesmanagement.security.domain.利用者;
import com.example.salesmanagement.security.domain.利用者状態;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割の集まり;
import java.util.Optional;
import java.util.stream.Collectors;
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
        return Optional.ofNullable(mapper.利用者を探す(ログインID.値()))
                .map(行 -> new 利用者(
                        new ログインID(行.ログインID()),
                        new パスワードハッシュ(行.パスワードハッシュ()),
                        利用者状態.valueOf(行.利用者状態()),
                        new 役割の集まり(mapper.役割を探す(ログインID.値()).stream()
                                .map(役割::名称から)
                                .collect(Collectors.toSet())),
                        new ログインの失敗(行.連続失敗回数(), 行.ロック日時()),
                        行.初回設定済()));
    }

    @Override
    public Optional<ログインの失敗> ログインの失敗を排他して読む(ログインID ログインID) {
        return Optional.ofNullable(mapper.失敗を排他して読む(ログインID.値()))
                .map(行 -> new ログインの失敗(行.連続失敗回数(), 行.ロック日時()));
    }

    @Override
    public void ログインの失敗を残す(ログインID ログインID, ログインの失敗 失敗) {
        mapper.失敗を残す(ログインID.値(), 失敗);
    }

    @Override
    public void パスワードを決めて残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
        mapper.パスワードを決めて残す(ログインID.値(), ハッシュ.値());
    }

    @Override
    public ログインIDの一覧 パスワード未設定の利用者() {
        return new ログインIDの一覧(mapper.パスワード未設定のログインID().stream().map(ログインID::new).toList());
    }

    @Override
    public void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
        mapper.パスワードハッシュを更新する(ログインID.値(), ハッシュ.値());
    }
}
