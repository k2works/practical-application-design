package com.example.productionmanagement.production.presentation;

import java.util.Optional;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Objects;
import java.util.Map;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.application.完了の訂正;
import com.example.productionmanagement.production.application.現場の選択肢の照会;
import com.example.productionmanagement.production.application.生産指示の照会;
import com.example.productionmanagement.production.domain.不足理由;
import com.example.productionmanagement.production.domain.不足理由の確認待ち;
import com.example.productionmanagement.production.domain.実績の履歴;
import com.example.productionmanagement.production.domain.実績番号;
import com.example.productionmanagement.production.domain.生産指示;
import com.example.productionmanagement.production.domain.訂正の依頼;
import com.example.productionmanagement.production.domain.訂正の元;
import com.example.productionmanagement.production.domain.超過の確認待ち;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.現場の端末;
import com.example.productionmanagement.shared.登録済み;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 登録した完了の数を直す画面（US-25）。 */
@Controller
public class 実績の訂正画面 {

    private static final String 場所 = "/production-lots/{number}/results/{sequence}/corrections/{result}";

    private final 生産指示の照会 照会;
    private final 完了の訂正 訂正;
    private final 現場の選択肢の照会 選択肢の照会;
    private final 現場の端末 端末;

    public 実績の訂正画面(生産指示の照会 照会, 完了の訂正 訂正, 現場の選択肢の照会 選択肢の照会, 現場の端末 端末) {
        this.照会 = 照会;
        this.訂正 = 訂正;
        this.選択肢の照会 = 選択肢の照会;
        this.端末 = 端末;
    }

    @GetMapping(場所)
    ModelAndView 表示する(@PathVariable String number, @PathVariable String sequence, @PathVariable String result) {
        生産指示 指示 = 指示を探す(number, sequence);
        実績の履歴 元 = 元を探す(指示, result);
        実績の入力 入力 = new 実績の入力(実績の入力.空().request(), String.valueOf(元.加工数()), "", 元.担当者().値(), "",
                元.不足理由(), "");
        return 画面を作る(new 訂正中(指示, 元, 入力, ""));
    }

    @PostMapping(場所)
    ModelAndView 訂正する(@PathVariable Map<String, String> 場所の値, 実績の入力 入力, HttpServletRequest 要求,
            RedirectAttributes 次の画面) {
        訂正中 訂正の途中 = 途中を作る(場所の値, 入力, 要求.getParameter("correction"));
        生産指示 指示 = 訂正の途中.指示();
        Optional<ModelAndView> 断り = 直す(訂正の途中, 要求.isUserInRole("生産管理課"));
        if (断り.isPresent()) {
            return 断り.get();
        }
        次の画面.addFlashAttribute("message", 指示.ロット().値() + " の実績を訂正しました。");
        return new ModelAndView("redirect:/production-lots/" + 指示.ロット().値() + "/results/" + 指示.工順());
    }

    /** 直せなければ、入力を残した画面を返す。 */
    private Optional<ModelAndView> 直す(訂正中 途中, boolean 前の日も直せる) {
        try {
            訂正.訂正する(途中.指示().ロット(), 依頼(途中, 前の日も直せる));
        } catch (不足理由の確認待ち 違反) {
            return Optional.of(断る(途中, 違反).addObject("shortage", true));
        } catch (超過の確認待ち 違反) {
            return Optional.of(断る(途中, 違反).addObject("over", true));
        } catch (登録済み 違反) {
            ModelAndView 画面 = 断る(途中, 違反);
            画面.setStatus(HttpStatus.CONFLICT);
            return Optional.of(画面);
        } catch (業務ルール違反 違反) {
            return Optional.of(断る(途中, 違反));
        }
        return Optional.empty();
    }

    private 訂正中 途中を作る(Map<String, String> 場所の値, 実績の入力 入力, String 理由) {
        生産指示 指示 = 指示を探す(場所の値.get("number"), 場所の値.get("sequence"));
        return new 訂正中(指示, 元を探す(指示, 場所の値.get("result")), 入力, Objects.requireNonNullElse(理由, ""));
    }

    private static 訂正の依頼 依頼(訂正中 途中, boolean 前の日も直せる) {
        return new 訂正の依頼(new 訂正の元(途中.元().番号(), 途中.理由()), 途中.指示().工順(), 途中.入力().内容(),
                途中.入力().超過を承知(), 前の日も直せる);
    }

    private ModelAndView 断る(訂正中 途中, 業務ルール違反 違反) {
        ModelAndView 画面 = 画面を作る(new 訂正中(途中.指示(), 途中.元(), 途中.入力().入れ直す(), 途中.理由()));
        画面.addObject("error", 違反.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private ModelAndView 画面を作る(訂正中 途中) {
        return new ModelAndView("production/correction")
                .addObject("lot", 途中.指示().ロット().値())
                .addObject("sequence", 途中.指示().工順())
                .addObject("result", 途中.元().番号().値())
                .addObject("before", 途中.元().加工数())
                .addObject("over", false)
                .addObject("shortage", !途中.入力().reason().isEmpty())
                .addObject("reasons", 不足理由.values())
                .addObject("workers", 端末.担当者の欄(
                        選択肢の照会.選択肢(照会.今日()).担当者().選べる人(), 途中.入力().worker()))
                .addObject("correction", 途中.理由())
                .addObject("input", 途中.入力());
    }

    private 実績の履歴 元を探す(生産指示 指示, String 番号) {
        return 照会.実績の履歴(指示.ロット(), 指示.工順()).値().stream()
                .filter(行 -> 行.番号().equals(new 実績番号(番号)))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private 生産指示 指示を探す(String 番号, String 工順) {
        try {
            return 照会.工程の指示(new ロット番号(番号), Integer.parseInt(工順))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        } catch (NumberFormatException 例外) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, null, 例外);
        }
    }

    /** 画面に出している訂正。 */
    private record 訂正中(生産指示 指示, 実績の履歴 元, 実績の入力 入力, String 理由) {
    }
}
