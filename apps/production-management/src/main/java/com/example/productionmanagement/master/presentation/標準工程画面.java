package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.標準工程の変更;
import com.example.productionmanagement.master.application.標準工程の照会;
import com.example.productionmanagement.master.application.製品の照会;
import com.example.productionmanagement.master.domain.標準工程の設定;
import com.example.productionmanagement.master.domain.標準工程の選択肢;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** マスタ管理の画面（S-15）の、製品の標準工程、使用金型、基準日程（US-02）。 */
@Controller
@RequestMapping("/masters/products/{code}/routing")
public class 標準工程画面 {

    private final 製品の照会 製品の照会;
    private final 標準工程の照会 照会;
    private final 標準工程の変更 変更;

    public 標準工程画面(製品の照会 製品の照会, 標準工程の照会 照会, 標準工程の変更 変更) {
        this.製品の照会 = 製品の照会;
        this.照会 = 照会;
        this.変更 = 変更;
    }

    @GetMapping
    ModelAndView 表示する(@PathVariable String code) {
        製品 製品 = 探す(code);
        return 画面を作る(製品, 行を作る(製品, 照会.選択肢()), 製品.状態().版());
    }

    /** ほかの人が先に変えていたときは、入力ではなく、いまの値を示す。 */
    @PostMapping
    ModelAndView 設定する(@PathVariable String code, 標準工程の入力 入力, RedirectAttributes 次の画面) {
        製品 製品 = 探す(code);
        標準工程の選択肢 選択肢 = 照会.選択肢();
        try {
            変更.設定する(製品, 入力.設定(選択肢), 入力.version());
        } catch (登録済み 違反) {
            return 断る(表示する(code), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(製品, 入力を残す(行を作る(製品, 選択肢), 入力), 入力.version()),
                    違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        次の画面.addFlashAttribute("message", code + " の標準工程を設定しました。");
        return new ModelAndView("redirect:/masters/products");
    }

    private 製品 探す(String code) {
        return 製品の照会.製品を探す(new 製品コード(code))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    /** 製品区分で使える工程だけを並べる。 */
    private List<工程の設定の表示> 行を作る(製品 製品, 標準工程の選択肢 選択肢) {
        標準工程の設定 設定 = 照会.標準工程(製品.コード());
        return 製品.内容().区分().標準工程().値().stream()
                .map(コード -> 工程の設定の表示.作る(選択肢.工程().選ぶ(コード), 設定, 選択肢.設備())).toList();
    }

    private static List<工程の設定の表示> 入力を残す(List<工程の設定の表示> 行, 標準工程の入力 入力) {
        return IntStream.range(0, 行.size()).mapToObj(位置 -> 行.get(位置).入力を残す(入力, 位置)).toList();
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 応答) {
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private ModelAndView 画面を作る(製品 製品, List<工程の設定の表示> 行, int 版) {
        return new ModelAndView("master/product-routing")
                .addObject("product", 製品の表示.作る(製品))
                .addObject("steps", 行)
                .addObject("molds", 照会.選択肢().金型().値())
                .addObject("version", 版);
    }
}
