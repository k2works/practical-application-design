package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.パスワードハッシュ;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインIDの一覧;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import com.example.salesmanagement.security.domain.利用者;
import com.example.salesmanagement.security.domain.利用者状態;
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
        return Optional.ofNullable(mapper.利用者を探す(ログインID.値()))
                .map(行 -> new 利用者(
                        new ログインID(行.ログインID()),
                        new パスワードハッシュ(行.パスワードハッシュ()),
                        利用者状態.valueOf(行.利用者状態())));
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
