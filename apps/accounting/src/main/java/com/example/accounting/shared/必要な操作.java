package com.example.accounting.shared;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 必要な操作。
 * 画面と API の入口が、呼び出しに必要な操作を宣言する。宣言のない入口は、誰も使えない（ADR-013）。
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface 必要な操作 {

    /** 役割が許していれば、入口を使える。 */
    操作 value();
}
