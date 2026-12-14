package com.example.salesmanagement.retail.presentation;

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

    @ExceptionHandler(業務ルール違反.class)
    public ProblemDetail 業務ルール違反(業務ルール違反 違反) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, 違反.getMessage());
    }
}
