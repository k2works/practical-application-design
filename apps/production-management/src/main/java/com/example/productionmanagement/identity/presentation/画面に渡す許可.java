package com.example.productionmanagement.identity.presentation;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** どの画面でも permission で許可を尋ねられるようにする。業務のパッケージは identity を参照しない。 */
@ControllerAdvice
public class 画面に渡す許可 {

    @ModelAttribute("permission")
    操作の許可 許可(Authentication ログイン中) {
        return new 操作の許可(認証の情報.役割(ログイン中));
    }
}
