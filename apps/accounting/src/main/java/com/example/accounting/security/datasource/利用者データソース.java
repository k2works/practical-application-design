package com.example.accounting.security.datasource;

import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.ログインIDの一覧;
import com.example.accounting.security.domain.利用者リポジトリ;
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
    public ログインIDの一覧 パスワード未設定の利用者() {
        return new ログインIDの一覧(mapper.パスワード未設定のログインID().stream().map(ログインID::new).toList());
    }

    @Override
    public void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
        mapper.パスワードハッシュを更新する(ログインID.値(), ハッシュ.値());
    }
}
