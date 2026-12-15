package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import com.example.salesmanagement.security.domain.役割操作権限;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.security.domain.操作許可ポリシー;
import com.example.salesmanagement.security.domain.権限設定リポジトリ;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 利用者が操作をできるかを答える。役割と状態は、そのつど読む。
 */
@Service
public class 認可の照会 {

    private final 利用者リポジトリ 利用者一覧;
    private final 権限設定リポジトリ 権限一覧;
    private final 操作許可ポリシー ポリシー = new 操作許可ポリシー();

    public 認可の照会(利用者リポジトリ 利用者一覧, 権限設定リポジトリ 権限一覧) {
        this.利用者一覧 = 利用者一覧;
        this.権限一覧 = 権限一覧;
    }

    /** 利用者が使える操作。メニューの組み立てに使う。 */
    public Set<操作> 使える操作(ログインID ログインID) {
        役割操作権限 権限 = 権限一覧.役割操作権限を読む();
        return 利用者一覧.利用者を探す(ログインID)
                .map(利用者 -> Arrays.stream(操作.values())
                        .filter(操作 -> ポリシー.許すか(利用者, 操作, 権限))
                        .collect(Collectors.toSet()))
                .orElseGet(Set::of);
    }

    /** 有効な利用者が、初回のパスワードをまだ設定していない。 */
    public boolean 初回設定が必要か(ログインID ログインID) {
        return 利用者一覧.利用者を探す(ログインID)
                .filter(利用者 -> 利用者.有効() && !利用者.初回設定済())
                .isPresent();
    }

    public boolean 許すか(ログインID ログインID, 操作 操作) {
        return 利用者一覧.利用者を探す(ログインID)
                .filter(利用者 -> ポリシー.許すか(利用者, 操作, 権限一覧.役割操作権限を読む()))
                .isPresent();
    }
}
