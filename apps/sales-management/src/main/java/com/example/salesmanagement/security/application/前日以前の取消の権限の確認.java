package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.shared.前日以前の取消の権限;
import com.example.salesmanagement.shared.操作者の提供;
import java.util.stream.StreamSupport;
import org.springframework.stereotype.Service;

/** 前日以前の販売を取り消せるのは、管理者（専務）の役割を持つ利用者だけ。役割は、そのつど読む。 */
@Service
public class 前日以前の取消の権限の確認 implements 前日以前の取消の権限 {

    private final 利用者リポジトリ 利用者一覧;
    private final 操作者の提供 操作者;

    public 前日以前の取消の権限の確認(利用者リポジトリ 利用者一覧, 操作者の提供 操作者) {
        this.利用者一覧 = 利用者一覧;
        this.操作者 = 操作者;
    }

    @Override
    public boolean 持つ() {
        return 利用者一覧.利用者を探す(new ログインID(操作者.ログインID()))
                .filter(利用者 -> 利用者.有効()
                        && StreamSupport.stream(利用者.役割().spliterator(), false).anyMatch(役割.管理者::equals))
                .isPresent();
    }
}
