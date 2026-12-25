package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.shared.操作者の提供;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** ログインしている利用者を、操作者として渡す。 */
@Component
public class ログイン中の操作者 implements 操作者の提供 {

    @Override
    public String ログインID() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getName)
                .orElseThrow(() -> new IllegalStateException("ログインしている利用者がいません"));
    }
}
