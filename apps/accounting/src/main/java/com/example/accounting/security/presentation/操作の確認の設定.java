package com.example.accounting.security.presentation;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 操作の確認の設定。
 * すべての画面と API の入口で、操作を確かめる。
 */
@Configuration
public class 操作の確認の設定 implements WebMvcConfigurer {

    private final 操作の確認 確認;

    private final ログインの状態の確認 状態の確認;

    public 操作の確認の設定(ログインの状態の確認 状態の確認, 操作の確認 確認) {
        this.状態の確認 = 状態の確認;
        this.確認 = 確認;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // ログインが使えるかを先に確かめる。
        registry.addInterceptor(状態の確認);
        registry.addInterceptor(確認);
    }
}
