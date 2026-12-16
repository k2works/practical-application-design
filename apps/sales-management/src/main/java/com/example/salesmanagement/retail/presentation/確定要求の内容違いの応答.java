package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.確定要求の内容違い;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 同じ確定要求 ID で違う内容の確定は 409 で返す。業務ルール違反（422）は、全体の共通の応答が受ける。
 */
@RestControllerAdvice(basePackageClasses = 店頭販売API.class)
public class 確定要求の内容違いの応答 {

    private static final String 種類の名前 = "code";

    /** 端末が区別できるように、種類のコードと記録済みの販売番号を付ける。 */
    @ExceptionHandler(確定要求の内容違い.class)
    public ProblemDetail 内容違い(確定要求の内容違い 違い) {
        ProblemDetail 応答 = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, 違い.getMessage());
        応答.setProperty(種類の名前, "REQUEST_CONTENT_MISMATCH");
        応答.setProperty("saleNumber", 違い.記録済みの番号());
        return 応答;
    }
}
