package com.example.accounting.security.presentation;

import java.util.Optional;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/**
 * ログインの入力済みの値。
 * 開発環境とデモ環境で、ログインの画面に入力しておく利用者 ID とパスワード。メモリにだけ持つ。
 */
@Component
public class ログインの入力済みの値 {

    private final List<値> 覚えた値 = new CopyOnWriteArrayList<>();

    void 覚える(String loginId, String password) {
        覚えた値.add(new 値(loginId, password));
    }

    /** 選んだ利用者の値。選んでいないか、覚えていなければ、最初に覚えた利用者の値。 */
    Optional<値> 取り出す(String loginId) {
        return 覚えた値.stream().filter(値 -> 値.loginId().equals(loginId)).findFirst()
                .or(() -> 覚えた値.stream().findFirst());
    }

    List<String> 利用者の一覧() {
        return 覚えた値.stream().map(値::loginId).toList();
    }

    /**
     * 入力しておく利用者 ID とパスワードの組。
     */
    record 値(String loginId, String password) {
    }
}
