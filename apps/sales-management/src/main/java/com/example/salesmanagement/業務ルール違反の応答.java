package com.example.salesmanagement;

import com.example.salesmanagement.shared.業務ルール違反;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * すべての REST API で、業務ルール違反は、利用者が直せる内容を 422 の Problem Details で返す。
 * コンテキストごとに同じ処理を持たない。最後の受け皿なので、優先順位は最も低くし、個別の応答（確定要求の内容違いなど）を先に使う。画面（HTML）は対象にしない。画面は、違反を受けて入力を残して直させる。
 */
@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice(annotations = RestController.class)
public class 業務ルール違反の応答 {

    @ExceptionHandler(業務ルール違反.class)
    public ProblemDetail 業務ルール違反(業務ルール違反 違反) {
        ProblemDetail 応答 = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, 違反.getMessage());
        応答.setProperty("code", "BUSINESS_RULE_VIOLATION");
        return 応答;
    }
}
