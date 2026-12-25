package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.application.棚卸の準備;
import com.example.salesmanagement.stock.application.棚卸の記録;
import com.example.salesmanagement.stock.application.棚卸の表;
import com.example.salesmanagement.stock.domain.帳簿の行;
import com.example.salesmanagement.stock.domain.差異理由;
import com.example.salesmanagement.stock.domain.棚卸の確定;
import com.example.salesmanagement.stock.domain.棚卸明細;
import java.nio.charset.StandardCharsets;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-17 棚卸（US-33）。保管場所を選んで開始し、数える表に実数を入れて確定する。確定は PRG。
 * 誤りは、理由と入力を残して同じ表に戻す。開始のあとで動いたロットは、今の帳簿数を出して、実数を空にする。
 */
@Controller
@RequestMapping("/stock/stocktakes")
public class 棚卸画面 {

    private static final String エラー = "error";

    private final 棚卸の準備 準備;
    private final 棚卸の記録 記録;

    public 棚卸画面(棚卸の準備 準備, 棚卸の記録 記録) {
        this.準備 = 準備;
        this.記録 = 記録;
    }

    @GetMapping("/new")
    public String 開く(Model model) {
        return 選ぶ(model);
    }

    @PostMapping
    public String 開始する(@RequestParam(name = "location", defaultValue = "") String 場所, Model model) {
        try {
            return "redirect:/stock/stocktakes/" + 記録.開始する(場所).番号().値();
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラー, 違反.getMessage());
            return 選ぶ(model);
        }
    }

    @GetMapping("/{number}")
    public String 数える(@PathVariable("number") String 番号, Model model) {
        return 表を出す(番号, new 棚卸のフォーム(null, null, null, null, null, null, null), model);
    }

    @PostMapping("/{number}/confirm")
    public String 確定する(@PathVariable("number") String 番号, @ModelAttribute("input") 棚卸のフォーム 入力,
            Model model, RedirectAttributes 転送) {
        try {
            棚卸の確定 確定 = 記録.確定する(番号, 入力.数えた結果にする());
            転送.addFlashAttribute("counted", new 確定した棚卸(
                    番号, 確定.調整().調整().size(), 確定.明細().明細().stream().filter(棚卸明細::廃棄).count()));
            return "redirect:/stock/stocktakes/new";
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラー, 違反.getMessage());
            return 表を出す(番号, 入力, model);
        }
    }

    @GetMapping("/{number}/sheet")
    public String 棚卸表を出す(@PathVariable("number") String 番号, Model model) {
        try {
            model.addAttribute("sheet", 準備.表を開く(番号));
            return "stock/stocktake-sheet";
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラー, 違反.getMessage());
            return 選ぶ(model);
        }
    }

    @GetMapping("/{number}/sheet.csv")
    public ResponseEntity<byte[]> 棚卸表のCSVを出す(@PathVariable("number") String 番号) {
        try {
            String csv = 棚卸表のCSV.作る(準備.表を開く(番号));
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, "text/csv;charset=UTF-8")
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"stocktake_" + 番号 + ".csv\"")
                    .body(csv.getBytes(StandardCharsets.UTF_8));
        } catch (業務ルール違反 _) {
            return ResponseEntity.notFound().build();
        }
    }

    private String 表を出す(String 番号, 棚卸のフォーム 入力, Model model) {
        try {
            棚卸の表 表 = 準備.表を開く(番号);
            model.addAttribute("sheet", 表);
            model.addAttribute("rows", 行にする(表, 入力));
            model.addAttribute("reasons", Arrays.asList(差異理由.values()));
            return "stock/stocktake-count";
        } catch (業務ルール違反 違反) {
            if (!model.containsAttribute(エラー)) {
                model.addAttribute(エラー, 違反.getMessage());
            }
            return 選ぶ(model);
        }
    }

    private static List<数える行> 行にする(棚卸の表 表, 棚卸のフォーム 入力) {
        List<帳簿の行> 帳簿 = 表.帳簿().行();
        return IntStream.range(0, 帳簿.size()).mapToObj(番号 -> 行(番号, 帳簿.get(番号), 表, 入力)).toList();
    }

    private static 数える行 行(int 番号, 帳簿の行 帳簿, 棚卸の表 表, 棚卸のフォーム 入力) {
        String 商品 = 帳簿.ロット().商品().値();
        String ロット = 帳簿.ロット().ロット().値();
        var 前 = 入力.入力(商品, ロット);
        boolean 動いた = 前.isPresent() && 前.get().帳簿数() != 帳簿.残数();
        var 残す = 前.filter(入力の行 -> !動いた);
        boolean 切れた = 帳簿.期限().切れている(表.今日());
        long 残日数 = ChronoUnit.DAYS.between(表.今日(), 帳簿.期限().日());
        return new 数える行(番号, 商品, ロット, 帳簿.期限().日().toString(), 残日数, 帳簿.残数(), 切れた, 動いた,
                残す.map(棚卸のフォーム.行の入力::実数).orElse(""), 残す.map(棚卸のフォーム.行の入力::理由).orElse(""),
                残す.map(棚卸のフォーム.行の入力::備考).orElse(""), 残す.map(棚卸のフォーム.行の入力::廃棄).orElse(false));
    }

    private String 選ぶ(Model model) {
        model.addAttribute("locations", 準備.保管場所の選択肢());
        return "stock/stocktake-new";
    }
}
