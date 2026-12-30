package com.example.productionmanagement.demand.presentation;

import com.example.productionmanagement.demand.application.能力の照合;
import com.example.productionmanagement.demand.domain.設備の負荷;
import com.example.productionmanagement.master.domain.設備一覧;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/** 能力計画の画面（US-42）。 */
@Controller
public class 能力計画画面 {

    private final 能力の照合 照合;

    public 能力計画画面(能力の照合 照合) {
        this.照合 = 照合;
    }

    record 行(LocalDate week, String equipment, String days, boolean over) {

        static 行 作る(設備の負荷 負荷, 設備一覧 設備) {
            return new 行(負荷.週(), 設備.名称(負荷.設備()), 負荷.日数().toPlainString(), 負荷.超過());
        }
    }

    @GetMapping("/demand/capacity")
    ModelAndView 表示する() {
        能力の照合.照合の結果 結果 = 照合.照合する();
        List<行> 行の並び = 結果.計画().値().stream().map(負荷 -> 行.作る(負荷, 結果.設備())).toList();
        return new ModelAndView("demand/capacity")
                .addObject("rows", 行の並び)
                .addObject("excluded", 結果.除いた製品())
                .addObject("capacity", 設備の負荷.週の能力);
    }
}
