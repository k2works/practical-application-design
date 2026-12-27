package com.example.productionmanagement.production.presentation;

import java.time.format.DateTimeFormatter;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.production.domain.不足理由の確認待ち;
import com.example.productionmanagement.production.domain.不足理由;
import com.example.productionmanagement.production.domain.超過の確認待ち;
import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.application.完了の受け付け方;
import com.example.productionmanagement.production.application.完了の登録;
import java.util.Map;
import com.example.productionmanagement.production.application.現場の選択肢;
import com.example.productionmanagement.production.application.現場の選択肢の照会;
import com.example.productionmanagement.production.application.生産指示の照会;
import com.example.productionmanagement.production.domain.実績の履歴;
import com.example.productionmanagement.production.domain.工程実績;
import com.example.productionmanagement.production.domain.生産指示;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.現場の端末;
import com.example.productionmanagement.shared.登録済み;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 工程実績の入力の画面（S-08）。1 つの工程の完了を登録する。 */
@Controller
public class 工程実績画面 {

    private static final DateTimeFormatter 日時の形 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final String 後入力できる役割 = "生産管理課";

    private final 生産指示の照会 照会;
    private final 現場の選択肢の照会 選択肢の照会;
    private final 完了の登録 登録;
    private final 現場の端末 端末;

    public 工程実績画面(生産指示の照会 照会, 現場の選択肢の照会 選択肢の照会, 完了の登録 登録,
            現場の端末 端末) {
        this.照会 = 照会;
        this.選択肢の照会 = 選択肢の照会;
        this.登録 = 登録;
        this.端末 = 端末;
    }

    /** 紙で続けた分を後から入れる欄を出すかどうか。現場の利用者には出さない。 */
    @ModelAttribute("lateEntry")
    boolean 後入力できる(HttpServletRequest 要求) {
        return 要求.isUserInRole(後入力できる役割);
    }

    @GetMapping("/production-lots/{number}/results/{sequence}")
    ModelAndView 表示する(@PathVariable String number, @PathVariable String sequence) {
        return 画面を作る(指示を探す(number, sequence), 実績の入力.空());
    }

    @PostMapping("/production-lots/{number}/results/{sequence}")
    ModelAndView 完了する(@PathVariable Map<String, String> 場所, 実績の入力 入力,
            HttpServletRequest 要求, RedirectAttributes 次の画面) {
        String number = 場所.get("number");
        String sequence = 場所.get("sequence");
        生産指示 指示 = 指示を探す(number, sequence);
        try {
            次の画面.addFlashAttribute("message", 完了させる(指示, 入力, 要求));
        } catch (不足理由の確認待ち 違反) {
            return 断る(指示を探す(number, sequence), 入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT)
                    .addObject("shortage", true);
        } catch (超過の確認待ち 違反) {
            return 断る(指示を探す(number, sequence), 入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT)
                    .addObject("over", true);
        } catch (登録済み 違反) {
            return 断る(指示を探す(number, sequence), 入力, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(指示を探す(number, sequence), 入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return new ModelAndView("redirect:/work-instructions/" + 指示.予定().予定日());
    }

    @PostMapping("/production-lots/{number}/results/{sequence}/start")
    ModelAndView 着手する(@PathVariable String number, @PathVariable String sequence, 実績の入力 入力,
            RedirectAttributes 次の画面) {
        生産指示 指示 = 指示を探す(number, sequence);
        try {
            登録.着手する(指示.ロット(), 指示.工順(), new 担当者コード(入力.worker()), 確定要求ID.読む(入力.request()));
            端末.担当者を覚える(入力.worker());
            次の画面.addFlashAttribute("message", number + " の着手を記録しました。");
        } catch (登録済み 違反) {
            return 断る(指示を探す(number, sequence), 入力, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(指示を探す(number, sequence), 入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return new ModelAndView("redirect:/work-instructions/" + 指示.予定().予定日());
    }

    /** 完了を登録して、知らせる文を返す。 */
    private String 完了させる(生産指示 指示, 実績の入力 入力, HttpServletRequest 要求) {
        工程実績 実績 = 登録.完了する(指示.ロット(), 指示.工順(), 入力.内容(), 受け付け方(入力, 要求));
        端末.担当者を覚える(実績.内容().担当者().値());
        return "%s の%sを、%d 個で完了しました。".formatted(指示.ロット().値(),
                選択肢の照会.選択肢(照会.今日()).工程().名称(指示.工程()), 実績.内容().加工数().値());
    }

    private static 完了の受け付け方 受け付け方(実績の入力 入力, HttpServletRequest 要求) {
        if (!入力.workedAt().isBlank() && !要求.isUserInRole(後入力できる役割)) {
            throw new 業務ルール違反("作業日・時刻を入れられるのは、生産管理課だけです");
        }
        return new 完了の受け付け方(入力.超過を承知(), 入力.作業日時());
    }

    private ModelAndView 断る(生産指示 指示, 実績の入力 入力, 業務ルール違反 違反, HttpStatus 応答) {
        ModelAndView 画面 = 画面を作る(指示, 入力.入れ直す());
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private ModelAndView 画面を作る(生産指示 指示, 実績の入力 入力) {
        現場の選択肢 選択肢 = 選択肢の照会.選択肢(照会.今日());
        return new ModelAndView("production/process-result")
                .addObject("work", 指示の表示.作る(指示, 選択肢, 照会.使用金型(指示), false))
                .addObject("expected", 照会.期待数量(指示.ロット(), 指示.工順()))
                .addObject("over", false)
                .addObject("shortage", !入力.reason().isEmpty())
                .addObject("reasons", 不足理由.values())
                .addObject("workers", 端末.担当者の欄(選択肢.担当者().選べる人(), 入力.worker()))
                .addObject("input", 入力)
                .addObject("history", 照会.実績の履歴(指示.ロット(), 指示.工順()).値().stream()
                        .map(行 -> new 履歴の表示(行.番号().値(), 行.加工数() + " 個", 行.担当者().値(), 行.不足理由(),
                                行.入力日時().format(日時の形) + 後入力の印(行), 行.実行者(), 行.訂正理由(), 行.訂正済()))
                        .toList())
                .addObject("result", 照会.完了の実績(指示.ロット(), 指示.工順())
                        .map(実績 -> 実績の表示.作る(実績, 担当者の名前(実績, 選択肢))).orElse(null));
    }

    private static String 後入力の印(実績の履歴 行) {
        return 行.後入力() ? "（後入力：作業 %s）".formatted(行.発生日時().format(日時の形)) : "";
    }

    /** 登録した後に止めた担当者は、コードで示す。 */
    private static String 担当者の名前(工程実績 実績, 現場の選択肢 選択肢) {
        return 選択肢.担当者().値().stream()
                .filter(担当者 -> 担当者.コード().equals(実績.内容().担当者()))
                .findFirst()
                .map(担当者::氏名)
                .orElseGet(() -> 実績.内容().担当者().値());
    }

    private 生産指示 指示を探す(String 番号, String 工順) {
        try {
            return 照会.工程の指示(new ロット番号(番号), Integer.parseInt(工順))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        } catch (NumberFormatException 例外) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, null, 例外);
        }
    }
}
