package com.example.accounting.testsupport;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** 認証を通す形で、サーバーを立てずに画面と API を呼ぶ。 */
public final class 画面の呼び出し {

    private 画面の呼び出し() {
    }

    public static MockMvc 用意する(WebApplicationContext context) {
        return MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }
}
