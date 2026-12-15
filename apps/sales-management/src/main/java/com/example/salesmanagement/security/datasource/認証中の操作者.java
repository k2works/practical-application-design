package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.操作者の提供;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 認証されている利用者を、操作者として答える。
 */
@MustSee(topic = MustSee.題材.認証, description = "記録に残る操作者の出どころ。業務の側は、Spring Security を知らずに操作者を受け取る。")
@Component
public class 認証中の操作者 implements 操作者の提供 {

    private final 利用者Mapper mapper;

    public 認証中の操作者(利用者Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public String ログインID() {
        Authentication 認証 = SecurityContextHolder.getContext().getAuthentication();
        if (認証 == null || !認証.isAuthenticated()) {
            throw new IllegalStateException("ログインしていない操作です");
        }
        return 認証.getName();
    }

    @Override
    public String 社員コード() {
        return mapper.社員コードを探す(ログインID());
    }
}
