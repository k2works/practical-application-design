package com.example.salesmanagement.shared.annotation.livingdocument;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * ガイドツアーの立ち寄り先。順路は「店頭の確定から売上まで」の 1 本。
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface GuidedTour {

    /** 順番。途中に足せるように、10 刻みで付ける。 */
    int rank();

    /** この順路での意味と、次に起きること。 */
    String description();
}
