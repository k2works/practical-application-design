package com.example.productionmanagement.demand.presentation;

import com.example.productionmanagement.demand.application.販売予測の取込;
import com.example.productionmanagement.demand.domain.予測の検証;
import com.example.productionmanagement.demand.domain.予測ファイル;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 販売予測の取込の画面（US-40）。 */
@Controller
@RequestMapping("/demand/forecasts")
public class 販売予測画面 {

    private final 販売予測の取込 取込;

    public 販売予測画面(販売予測の取込 取込) {
        this.取込 = 取込;
    }

    @GetMapping
    ModelAndView 表示する() {
        return new ModelAndView("demand/forecasts")
                .addObject("customers", 取込.顧客().値())
                .addObject("requestId", UUID.randomUUID().toString())
                .addObject("header", 予測ファイル.見出し);
    }

    @PostMapping
    ModelAndView 取り込む(@RequestParam String customer, @RequestParam String requestId, MultipartFile file,
            RedirectAttributes 次の画面) {
        try {
            予測の検証 検証 = 取込.取り込む(new 顧客コード(customer), 読む(file), 確定要求ID.読む(requestId));
            if (!検証.取り込める()) {
                return 断る("誤りがあるので、取り込みませんでした。").addObject("rows", 検証.誤り().値());
            }
            次の画面.addFlashAttribute("message", "販売予測を取り込みました（" + 検証.明細().値().size() + " 行）。");
            return new ModelAndView("redirect:/demand/forecasts");
        } catch (登録済み 違反) {
            ModelAndView 画面 = 断る(違反.getMessage());
            画面.setStatus(HttpStatus.CONFLICT);
            return 画面;
        } catch (業務ルール違反 違反) {
            return 断る(違反.getMessage());
        }
    }

    private ModelAndView 断る(String 理由) {
        ModelAndView 画面 = 表示する().addObject("error", 理由);
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private static 予測ファイル 読む(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new 業務ルール違反("ファイルを選んでください");
        }
        try {
            return 予測ファイル.読む(String.valueOf(file.getOriginalFilename()), file.getBytes());
        } catch (IOException 例外) {
            throw new UncheckedIOException(例外);
        }
    }
}
