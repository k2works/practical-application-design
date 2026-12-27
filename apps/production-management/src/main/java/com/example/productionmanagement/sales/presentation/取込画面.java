package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.shared.監視の記録;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.sales.application.発注ファイルの取込;
import com.example.productionmanagement.sales.application.発注ファイルの確認;
import com.example.productionmanagement.sales.domain.取込の結果;
import com.example.productionmanagement.sales.domain.発注ファイル;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 発注ファイル取込の画面（S-03）。確かめてから、同じファイルをもう一度選んで確定する。 */
@Controller
public class 取込画面 {

    private static final String 画面名 = "sales/import";
    private static final String 確認 = "check";

    private final 発注ファイルの取込 取込;
    private final 監視の記録 監視;

    public 取込画面(発注ファイルの取込 取込, 監視の記録 監視) {
        this.取込 = 取込;
        this.監視 = 監視;
    }

    @GetMapping("/imports")
    ModelAndView 表示する(@RequestParam(defaultValue = "") String customer) {
        return 画面を作る(customer, UUID.randomUUID().toString());
    }

    @PostMapping("/imports/check")
    ModelAndView 確かめる(@RequestParam String customer, @RequestParam String requestId, MultipartFile file) {
        try {
            発注ファイル ファイル = 読む(file);
            発注ファイルの確認 結果 = 取込.確かめる(new 顧客コード(customer), ファイル);
            return 画面を作る(customer, requestId)
                    .addObject(確認, 結果)
                    .addObject("fileName", ファイル.名前());
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(customer, requestId), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    @PostMapping("/imports")
    ModelAndView 確定する(取込の入力 入力, MultipartFile file, RedirectAttributes 次の画面) {
        try {
            取込の結果 結果 = 取込.確定する(new 顧客コード(入力.customer()), 読む(file), 確定要求ID.読む(入力.requestId()),
                    入力.方式());
            次の画面.addFlashAttribute("message",
                    "受注 %s を取り込みました（明細 %d 行）。".formatted(結果.受注番号(), 結果.明細数()));
            次の画面.addAttribute("customer", 入力.customer());
            return new ModelAndView("redirect:/imports");
        } catch (登録済み 違反) {
            return 取込を断る(入力, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 取込を断る(入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    private ModelAndView 画面を作る(String customer, String requestId) {
        List<選択肢> 顧客 = 取込.顧客().値().stream().map(選択肢::作る).toList();
        String 選んだ顧客 = customer.isEmpty() && !顧客.isEmpty() ? 取込.顧客().値().getFirst().コード().値() : customer;
        return new ModelAndView(画面名)
                .addObject("customers", 顧客)
                .addObject("customer", 選んだ顧客)
                .addObject("requestId", requestId)
                .addObject("header", 発注ファイル.見出し)
                .addObject("history", 取込.履歴(new 顧客コード(選んだ顧客)).値());
    }

    private static 発注ファイル 読む(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new 業務ルール違反("ファイルを選んでください");
        }
        try {
            return 発注ファイル.読む(String.valueOf(file.getOriginalFilename()), file.getBytes());
        } catch (IOException 例外) {
            throw new UncheckedIOException(例外);
        }
    }

    private ModelAndView 取込を断る(取込の入力 入力, 業務ルール違反 違反, HttpStatus 状態) {
        監視.残す(監視の出来事.IMPORT_FAILURE);
        return 断る(画面を作る(入力.customer(), 入力.requestId()), 違反, 状態);
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 状態) {
        画面.setStatus(状態);
        return 画面.addObject("error", 違反.getMessage());
    }
}
