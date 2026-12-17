package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.application.案内可否の変更;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/** S-04 顧客の詳細から、案内の希望（可・不可）を変える（US-10）。変えたら詳細に戻る（PRG）。 */
@Controller
@RequestMapping("/customers")
public class 案内可否の変更画面 {

    private final 案内可否の変更 変更;

    public 案内可否の変更画面(案内可否の変更 変更) {
        this.変更 = 変更;
    }

    @PostMapping("/{number}/guidance")
    public String 変える(@PathVariable String number, @RequestParam String value,
            @RequestParam(required = false) String confirmed) {
        案内可否 新しい値 = 案内可否.から(value);
        // 案内を「可」にするのは、お客さんが望んだと確かめたときだけ（断った人に案内が届かないように）
        if (新しい値 == 案内可否.可 && !"yes".equals(confirmed)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "案内を可にするには、お客さんの希望の確認が要ります");
        }
        try {
            変更.変える(new 顧客番号(number), 新しい値);
        } catch (業務ルール違反 違反) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, 違反.getMessage(), 違反);
        }
        return "redirect:/customers/" + number;
    }
}
