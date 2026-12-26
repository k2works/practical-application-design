package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.製品の一括登録;
import com.example.productionmanagement.master.domain.製品の一覧ファイル;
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

/** 製品の CSV 一括登録の画面（S-15）。 */
@Controller
public class 製品の取込画面 {

    private static final String 場所 = "/masters/products/import";

    private final 製品の一括登録 登録;

    public 製品の取込画面(製品の一括登録 登録) {
        this.登録 = 登録;
    }

    @GetMapping(場所)
    ModelAndView 表示する() {
        return 画面を作る();
    }

    @PostMapping(場所)
    ModelAndView 登録する(MultipartFile file, RedirectAttributes 次の画面) {
        try {
            製品の一覧ファイル 結果 = 登録.登録する(内容(file));
            if (!結果.登録できる()) {
                return 断る(画面を作る().addObject("errors", 結果.誤り().値()), "誤りのある行があるので、何も登録していません");
            }
            次の画面.addFlashAttribute("message", "製品を %d 件登録しました。".formatted(結果.内容().値().size()));
            return new ModelAndView("redirect:/masters/products");
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(), 違反.getMessage());
        }
    }

    private static ModelAndView 画面を作る() {
        return new ModelAndView("master/product-import").addObject("header", 製品の一覧ファイル.見出し);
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
