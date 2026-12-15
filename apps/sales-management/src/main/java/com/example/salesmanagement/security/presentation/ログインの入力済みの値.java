package com.example.salesmanagement.security.presentation;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import org.springframework.stereotype.Component;

/**
 * 開発環境とデモ環境で、ログインの画面に選べるようにしておく利用者とパスワード。メモリにだけ持つ。
 */
@Component
public class ログインの入力済みの値 {

    private final Map<String, String> 覚えた値 = new ConcurrentSkipListMap<>();

    void 覚える(String loginId, String password) {
        覚えた値.put(loginId, password);
    }

    List<値> 一覧() {
        return 覚えた値.entrySet().stream().map(組 -> new 値(組.getKey(), 組.getValue())).toList();
    }

    record 値(String loginId, String password) {
    }
}
