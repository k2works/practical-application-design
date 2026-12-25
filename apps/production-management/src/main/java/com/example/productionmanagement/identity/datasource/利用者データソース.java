package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.パスワードハッシュ;
import com.example.productionmanagement.identity.domain.ログインID;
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
        return Optional.ofNullable(mapper.利用者を探す(ログインID.値()))
                .map(行 -> new 利用者(
                        new ログインID(行.ログインID()),
                        行.利用者名(),
                        new パスワードハッシュ(行.パスワードハッシュ()),
                        利用者状態.valueOf(行.利用者状態()),
                        役割を読む(ログインID)));
    }

    private 役割の集まり 役割を読む(ログインID ログインID) {
        return new 役割の集まり(mapper.役割を探す(ログインID.値()).stream().map(役割::valueOf).collect(Collectors.toSet()));
    }

    @Override
    public void 初期パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
        mapper.初期パスワードを残す(ログインID.値(), ハッシュ.値());
    }
}
