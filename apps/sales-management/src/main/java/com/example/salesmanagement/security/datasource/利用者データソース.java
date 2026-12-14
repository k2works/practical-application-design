package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.パスワードハッシュ;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import java.util.List;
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
    public List<ログインID> パスワード未設定の利用者() {
        return mapper.パスワード未設定のログインID().stream().map(ログインID::new).toList();
    }

    @Override
    public void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
        mapper.パスワードハッシュを更新する(ログインID.値(), ハッシュ.値());
    }
}
