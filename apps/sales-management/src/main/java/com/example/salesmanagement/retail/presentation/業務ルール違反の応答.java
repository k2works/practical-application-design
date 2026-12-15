package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.確定要求の内容違い;
import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 業務ルール違反は、利用者が直せる内容を 422 の Problem Details で返す。
 */
@RestControllerAdvice(basePackageClasses = 店頭販売API.class)
public class 業務ルール違反の応答 {

    private static final String 種類の名前 = "code";

    @ExceptionHandler(業務ルール違反.class)
    public ProblemDetail 業務ルール違反(業務ルール違反 違反) {
        ProblemDetail 応答 = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, 違反.getMessage());
        応答.setProperty(種類の名前, "BUSINESS_RULE_VIOLATION");
        return 応答;
    }

    /** 端末が区別できるように、種類のコードと記録済みの販売番号を付ける。 */
    @ExceptionHandler(確定要求の内容違い.class)
    public ProblemDetail 内容違い(確定要求の内容違い 違い) {
        ProblemDetail 応答 = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, 違い.getMessage());
        応答.setProperty(種類の名前, "REQUEST_CONTENT_MISMATCH");
        応答.setProperty("saleNumber", 違い.記録済みの番号());
        return 応答;
    }
}
