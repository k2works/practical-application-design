package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.訂正要求の重複;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の確定済み;
import com.example.accounting.journal.domain.保存要求の内容違い;
import com.example.accounting.journal.domain.明細の誤り;
import com.example.accounting.journal.domain.確定できない仕訳;
import com.example.accounting.journal.domain.確定要求の重複;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.shared.更新の競合;
import com.example.accounting.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 仕訳の API の誤り。
 * Problem Details の形で、業務の言葉の理由と、画面が示す場所を決めるコードを返す。
 */
@RestControllerAdvice(assignableTypes = {仕訳API.class, 訂正API.class, 期首残高API.class})
public class 仕訳APIの誤り extends ResponseEntityExceptionHandler {

    private static final String 要求の食い違い = "REQUEST_ID_CONFLICT";

    @ExceptionHandler
    ProblemDetail 業務の規則に合わない(業務ルール違反 e) {
        return 誤り(HttpStatus.UNPROCESSABLE_CONTENT, "BUSINESS_RULE", e);
    }

    @ExceptionHandler
    ProblemDetail 起票日が使えない(起票日の誤り e) {
        return 誤り(HttpStatus.UNPROCESSABLE_CONTENT, "ENTRY_DATE", e);
    }

    @ExceptionHandler
    ProblemDetail 明細が使えない(明細の誤り e) {
        ProblemDetail 応答 = 誤り(HttpStatus.UNPROCESSABLE_CONTENT, "LINE", e);
        応答.setProperty("line", e.該当する行());
        return 応答;
    }

    @ExceptionHandler
    ProblemDetail 保存要求が食い違う(保存要求の内容違い e) {
        return 誤り(HttpStatus.CONFLICT, 要求の食い違い, e);
    }

    @ExceptionHandler
    ProblemDetail 確定要求が食い違う(確定要求の重複 e) {
        return 誤り(HttpStatus.CONFLICT, 要求の食い違い, e);
    }

    @ExceptionHandler
    ProblemDetail 訂正要求が食い違う(訂正要求の重複 e) {
        return 誤り(HttpStatus.CONFLICT, 要求の食い違い, e);
    }

    @ExceptionHandler
    ProblemDetail 版が古い(更新の競合 e) {
        return 誤り(HttpStatus.CONFLICT, "VERSION_CONFLICT", e);
    }

    @ExceptionHandler
    ProblemDetail 仕訳がない(仕訳の不在 e) {
        return 誤り(HttpStatus.NOT_FOUND, "NOT_FOUND", e);
    }

    @ExceptionHandler
    ProblemDetail 確定済みである(仕訳の確定済み e) {
        ProblemDetail 応答 = 誤り(HttpStatus.CONFLICT, "ALREADY_CONFIRMED", e);
        応答.setProperty("journalNumber", e.付いている番号());
        return 応答;
    }

    @ExceptionHandler
    ProblemDetail 確定の条件を満たさない(確定できない仕訳 e) {
        ProblemDetail 応答 = 誤り(HttpStatus.UNPROCESSABLE_CONTENT, "NOT_CONFIRMABLE", e);
        応答.setProperty("reasons", e.満たさない条件().理由());
        return 応答;
    }

    private static ProblemDetail 誤り(HttpStatus 状態, String コード, 業務ルール違反 e) {
        ProblemDetail 応答 = ProblemDetail.forStatusAndDetail(状態, e.getMessage());
        応答.setProperty("code", コード);
        return 応答;
    }
}
