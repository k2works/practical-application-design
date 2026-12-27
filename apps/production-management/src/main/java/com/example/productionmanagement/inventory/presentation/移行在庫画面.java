package com.example.productionmanagement.inventory.presentation;

import com.example.productionmanagement.inventory.application.移行在庫の登録;
import com.example.productionmanagement.inventory.domain.移行在庫ファイル;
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

/** 導入時の在庫の登録の画面。 */
@Controller
public class 移行在庫画面 {

    private static final String 場所 = "/stocks/opening";

    private final 移行在庫の登録 登録;

    public 移行在庫画面(移行在庫の登録 登録) {
        this.登録 = 登録;
    }

    @GetMapping(場所)
    ModelAndView 表示する() {
        return 画面を作る();
    }

    @PostMapping(場所)
    ModelAndView 登録する(MultipartFile file, RedirectAttributes 次の画面) {
        try {
            移行在庫ファイル 結果 = 登録.登録する(内容(file));
            if (!結果.登録できる()) {
                return 断る(画面を作る().addObject("errors", 結果.誤り().値()), "誤りのある行があるので、何も登録していません");
            }
            次の画面.addFlashAttribute("message", "移行在庫を %d 製品、合計 %d 個登録しました。棚卸の合計と照らしてください。"
                    .formatted(結果.内容().値().size(), 結果.内容().合計()));
            return new ModelAndView("redirect:/stocks");
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(), 違反.getMessage());
        }
    }

    private static ModelAndView 画面を作る() {
        return new ModelAndView("inventory/opening-stock").addObject("header", 移行在庫ファイル.見出し);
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
