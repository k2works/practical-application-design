package com.example.salesmanagement.tour;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * サイトシーイングの見どころ。認証を理解するときに、まず見る場所。順序はない。
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface MustSee {

    /** ここを見ると何が分かるか。 */
    String description();
}
