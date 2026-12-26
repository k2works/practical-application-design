package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.パスワードハッシュ;
import jakarta.servlet.http.HttpSession;

/**
 * ログインの覚え。
 * ログインしたときのパスワードを覚え、作り直された後のログインを切れるようにする。
 */
final class ログインの覚え {

    private static final String パスワード = ログインの覚え.class.getName() + ".password";

    private ログインの覚え() {
    }

    static void 覚える(HttpSession session, パスワードハッシュ ハッシュ) {
        session.setAttribute(パスワード, ハッシュ.値());
    }

    static boolean 古い(HttpSession session, パスワードハッシュ 今のハッシュ) {
        return session.getAttribute(パスワード) instanceof String 覚えた && !覚えた.equals(今のハッシュ.値());
    }
}
