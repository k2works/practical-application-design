package com.example.salesmanagement.shared.annotation.livingdocument;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * このパッケージの構成を決めた理由がある ADR。番号は、docs/adr/ のファイル名の先頭の 3 桁。
 */
@Documented
@Target(ElementType.PACKAGE)
@Retention(RetentionPolicy.RUNTIME)
public @interface 根拠 {

    String[] adr();
}
