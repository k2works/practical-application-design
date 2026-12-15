package com.example.salesmanagement.shared.annotation.livingdocument;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * サイトシーイングの見どころ。題材を理解するときに、まず見る場所。順序はない。
 */
@Documented
@Target({ElementType.TYPE, ElementType.PACKAGE})
@Retention(RetentionPolicy.RUNTIME)
public @interface MustSee {

    /** マップの題材。題材ごとに、別の文書になる。 */
    enum 題材 {
        認証,
        アーキテクチャ,
        監査
    }

    /** この場所を載せるマップの題材。 */
    題材 topic();

    /** ここを見ると何が分かるか。 */
    String description();
}
