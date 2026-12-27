package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.sales.application.受注残の移行;
import com.example.productionmanagement.sales.application.受注残の移行の結果;
import com.example.productionmanagement.sales.domain.移行受注ファイル;
import com.example.productionmanagement.shared.業務ルール違反;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 導入時の受注残の登録の画面。 */
@Controller
public class 受注残の移行画面 {

    private static final String 場所 = "/orders/opening";

    private final 受注残の移行 移行;

    public 受注残の移行画面(受注残の移行 移行) {
        this.移行 = 移行;
    }

    @GetMapping(場所)
    ModelAndView 表示する() {
        return 画面を作る();
    }

    @PostMapping(場所)
    ModelAndView 登録する(MultipartFile file, RedirectAttributes 次の画面) {
        try {
            受注残の移行の結果 結果 = 移行.登録する(内容(file));
            if (!結果.誤り().isEmpty()) {
                return 断る(画面を作る().addObject("errors", 結果.誤り()), "誤りのある行があるので、何も登録していません");
            }
            次の画面.addFlashAttribute("message", "受注残を %d 件の受注、合計 %d 個登録しました。元の一覧の合計と照らしてください。"
                    .formatted(結果.受注の件数(), 結果.数量の合計()));
            return new ModelAndView("redirect:" + 場所);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(), 違反.getMessage());
        }
    }

    private static ModelAndView 画面を作る() {
        return new ModelAndView("sales/opening-orders").addObject("header", 移行受注ファイル.見出し);
    }

    private static byte[] 内容(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new 業務ルール違反("ファイルを選んでください");
        }
        try {
            return file.getBytes();
        } catch (IOException 例外) {
            throw new UncheckedIOException(例外);
        }
    }

    private static ModelAndView 断る(ModelAndView 画面, String 理由) {
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面.addObject("error", 理由);
    }
}
