package com.example.salesmanagement.productplan.presentation;

import com.example.salesmanagement.productplan.application.商品企画の記録;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-20 商品企画（一覧と起こす）と、S-21 企画の詳細（試作の一覧、採用・見送り）（US-27）。
 * 起こす・採否は PRG。誤りは、メッセージと入力を残して、同じ画面に戻す。
 */
@Controller
@RequestMapping("/product-plans")
public class 商品企画画面 {

    private static final String 一覧の画面 = "productplan/product-plans";
    private static final String 詳細の画面 = "productplan/product-plan-detail";
    private static final String 詳細へ = "redirect:/product-plans/";
    private static final String エラー = "error";
    private static final String メッセージ = "message";

    private final 商品企画の記録 記録;
    private final 商品企画の照会 照会;

    public 商品企画画面(商品企画の記録 記録, 商品企画の照会 照会) {
        this.記録 = 記録;
        this.照会 = 照会;
    }

    @GetMapping
    public String 一覧(Model model) {
        model.addAttribute("plans", 照会.一覧().企画());
        return 一覧の画面;
    }

    @PostMapping
    public String 起こす(@RequestParam("name") String 名称, @RequestParam("aim") String 狙い,
            @RequestParam("channel") String 販路, Model model) {
        try {
            return 詳細へ + 記録.起こす(名称, 狙い, 販路).番号().値();
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラー, 違反.getMessage());
            model.addAttribute("input", new 企画の入力(名称, 狙い, 販路));
            return 一覧(model);
        }
    }

    @GetMapping("/{number}")
    public String 詳細(@PathVariable("number") String 番号, Model model) {
        return 照会.探す(番号).map(企画 -> 載せる(model, 企画))
                .orElseGet(() -> 見つからない(番号, model));
    }

    /** 試作の写真（連番は、企画の中の記録の古い順に 1 から）。画像として返す。 */
    @GetMapping("/{number}/photos/{seq}")
    public ResponseEntity<byte[]> 写真(@PathVariable("number") String 番号, @PathVariable("seq") int 連番) {
        return 照会.写真(番号, 連番)
                .map(写真 -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(写真.種類().内容の種類()))
                        .cacheControl(CacheControl.noStore())
                        .body(写真.内容()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{number}/adopt")
    public String 採用する(@PathVariable("number") String 番号, @RequestParam("reason") String 理由,
            Model model, RedirectAttributes 次の画面) {
        Optional<String> 失敗 = 試す(() -> 記録.採用する(番号, 理由));
        次の画面.addFlashAttribute(メッセージ, "採用しました");
        return 結果(番号, 失敗, model);
    }

    @PostMapping("/{number}/store-evaluation")
    public String 店舗の評価を残す(@PathVariable("number") String 番号, @RequestParam("memo") String メモ,
            Model model, RedirectAttributes 次の画面) {
        Optional<String> 失敗 = 試す(() -> 記録.店舗評価を記録する(番号, メモ));
        次の画面.addFlashAttribute(メッセージ, "店舗の評価を記録しました");
        return 結果(番号, 失敗, model);
    }

    @PostMapping("/{number}/reject")
    public String 見送る(@PathVariable("number") String 番号, @RequestParam("reason") String 理由,
            Model model, RedirectAttributes 次の画面) {
        Optional<String> 失敗 = 試す(() -> 記録.見送る(番号, 理由));
        次の画面.addFlashAttribute(メッセージ, "見送りました");
        return 結果(番号, 失敗, model);
    }

    /** 操作を試し、業務ルール違反なら、その理由を返す。 */
    private static Optional<String> 試す(Supplier<商品企画> 操作) {
        try {
            操作.get();
            return Optional.empty();
        } catch (業務ルール違反 違反) {
            return Optional.of(違反.getMessage());
        }
    }

    /** 失敗なら、理由を付けて詳細に戻る。成功なら、詳細へ移る（完了のメッセージは、移った先で出す）。 */
    private String 結果(String 番号, Optional<String> 失敗, Model model) {
        if (失敗.isPresent()) {
            model.addAttribute(エラー, 失敗.get());
            return 詳細(番号, model);
        }
        return 詳細へ + 番号;
    }

    private String 載せる(Model model, 商品企画 企画) {
        model.addAttribute("plan", 企画);
        model.addAttribute("lots", 照会.ロット(企画.番号().値()));
        model.addAttribute("photos", 照会.写真のある試作(企画.番号().値()));
        return 詳細の画面;
    }

    private String 見つからない(String 番号, Model model) {
        model.addAttribute(エラー, "商品企画 " + 番号 + " がありません");
        return 一覧(model);
    }

    /** 画面に戻すための、企画を起こす入力。 */
    public record 企画の入力(String name, String aim, String channel) {
    }
}
