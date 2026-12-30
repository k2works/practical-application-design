package com.example.accounting.closing.presentation;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 通知の印の登録。 */
@Configuration
public class 通知の印の設定 implements WebMvcConfigurer {

    /** 画面の後の処理は登録と逆の順なので、先に登録して、認可の確認が使える操作を足した後に動かす。 */
    private static final int 認可の確認より前 = -10;

    private final 通知の印 印;

    public 通知の印の設定(通知の印 印) {
        this.印 = 印;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(印).order(認可の確認より前);
    }
}
