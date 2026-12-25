package com.example.accounting.period.domain;

import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;

/**
 * 会計年度の重複。
 */
public class 会計年度の重複 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 会計年度の重複(決算期 決算期, Throwable 原因) {
        super("%d 年に始まる会計年度は、すでに作られています。".formatted(決算期.値()), 原因);
    }
}
