package com.example.productionmanagement.diemaking.presentation;

import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

/** 案件の操作を実行して、案件の画面に戻る。断られたら、理由を画面に出す。 */
@Component
class 案件の操作の実行 {

    private final 案件の画面の内容 内容;

    案件の操作の実行(案件の画面の内容 内容) {
        this.内容 = 内容;
    }

    ModelAndView 実行する(String 番号, String 知らせ, Runnable 操作) {
        try {
            操作.run();
        } catch (登録済み 違反) {
            return 断る(番号, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(番号, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        // 引数の多い画面の操作に RedirectAttributes を足さないように、ここで次の画面へ渡す。
        var 今の要求 = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        RequestContextUtils.getOutputFlashMap(今の要求.getRequest()).put("message", 知らせ);
        return new ModelAndView("redirect:/die-cases/" + 番号);
    }

    private ModelAndView 断る(String 番号, 業務ルール違反 違反, HttpStatus 状態) {
        ModelAndView 画面 = 内容.作る(new 案件番号(番号)).addObject("error", 違反.getMessage());
        画面.setStatus(状態);
        return 画面;
    }
}
