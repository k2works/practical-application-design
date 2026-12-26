package com.example.salesmanagement.productplan.presentation;

import com.example.salesmanagement.productplan.application.企画の商品登録;
import com.example.salesmanagement.productplan.application.企画の判断の記録;
import com.example.salesmanagement.productplan.domain.判断の区分;
import com.example.salesmanagement.productplan.application.商品企画の記録;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.粗利の見込み;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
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
    private final 企画の商品登録 商品登録;
    private final 企画の判断の記録 判断記録;

    public 商品企画画面(商品企画の記録 記録, 商品企画の照会 照会, 企画の商品登録 商品登録, 企画の判断の記録 判断記録) {
        this.判断記録 = 判断記録;
        this.記録 = 記録;
        this.照会 = 照会;
        this.商品登録 = 商品登録;
    }

    /**
     * 改良の元の企画番号（improve）を渡して開くと、起こす入力に、改良の名称と狙いを入れる（販売反応の「改良」から）。
     * 判断の理由は URL に載せず、サーバーで企画の判断から読む。いちばん新しい判断が「改良」でなければ入れない。
     */
    @GetMapping
    public String 開く(@RequestParam(name = "improve", defaultValue = "") String 改良の元, Model model) {
        改良の元の入力(改良の元).ifPresent(入力 -> model.addAttribute("input", 入力));
        return 一覧(model);
    }

    private Optional<企画の入力> 改良の元の入力(String 番号) {
        if (番号.isBlank()) {
            return Optional.empty();
        }
        return 照会.探す(番号).flatMap(企画 -> 判断記録.履歴(番号).最新()
                .filter(最新 -> 最新.区分() == 判断の区分.改良)
                .map(最新 -> new 企画の入力(企画.改良の名称(), "改良：" + 最新.理由(), "")));
    }

    private String 一覧(Model model) {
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

    /** 単価（任意）を渡すと、引き継ぐ原価との粗利の見込みを、商品にする欄に出す。 */
    @GetMapping("/{number}")
    public String 詳細(@PathVariable("number") String 番号,
            @RequestParam(name = "retailUnitPrice", required = false) String 単価, Model model) {
        return 照会.探す(番号).map(企画 -> 載せる(model, 企画, 単価))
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

    /** 採用した企画を、商品として登録する。名称と試作の原価は引き継ぐので、取扱い・課税・単価だけを受ける。 */
    @PostMapping("/{number}/product")
    public String 商品にする(@PathVariable("number") String 番号, @ModelAttribute("spec") 商品の指定 指定,
            Model model, RedirectAttributes 次の画面) {
        Optional<String> 失敗 = 試す(() -> {
            商品登録.登録する(番号, 指定.取扱(), 指定.課税(), 指定.単価());
            return null;
        });
        次の画面.addFlashAttribute(メッセージ, "商品として登録しました");
        return 結果(番号, 失敗, model);
    }

    /** 構成登録（S-09）で登録したギフトセットを、採用した企画の商品として紐づける。 */
    @PostMapping("/{number}/gift-set")
    public String ギフトセットを紐づける(@PathVariable("number") String 番号, @RequestParam("productCode") String 商品コード値,
            Model model, RedirectAttributes 次の画面) {
        Optional<String> 失敗 = 試す(() -> 商品登録.ギフトセットを紐づける(番号, 商品コード値));
        次の画面.addFlashAttribute(メッセージ, "ギフトセットを紐づけました");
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
    private static Optional<String> 試す(Supplier<?> 操作) {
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
            return 詳細(番号, null, model);
        }
        return 詳細へ + 番号;
    }

    private String 載せる(Model model, 商品企画 企画, String 単価) {
        model.addAttribute("plan", 企画);
        model.addAttribute("lots", 照会.ロット(企画.番号().値()));
        model.addAttribute("photos", 照会.写真のある試作(企画.番号().値()));
        model.addAttribute("product", 照会.商品(企画.番号().値()).map(商品コード::値).orElse(""));
        model.addAttribute("spec", 商品の指定.初期値().単価を入れる(単価));
        model.addAttribute("salesStart", 照会.販売開始日(企画.番号().値()).map(LocalDate::toString).orElse(""));
        粗利を載せる(model, 企画, 単価);
        return 詳細の画面;
    }

    /** 単価が入っていれば、引き継ぐ原価との粗利の見込みを載せる。単価が誤りなら、理由を出す。 */
    private static void 粗利を載せる(Model model, 商品企画 企画, String 単価) {
        if (単価 == null || 単価.isBlank()) {
            return;
        }
        try {
            粗利の見込み.見込む(企画.標準原価(), 商品の指定.初期値().単価を入れる(単価).単価())
                    .ifPresent(見込み -> model.addAttribute("margin", 見込み));
        } catch (業務ルール違反 違反) {
            model.addAttribute(エラー, 違反.getMessage());
        }
    }

    private String 見つからない(String 番号, Model model) {
        model.addAttribute(エラー, "商品企画 " + 番号 + " がありません");
        return 一覧(model);
    }

    /** 画面に戻すための、企画を起こす入力。 */
    public record 企画の入力(String name, String aim, String channel) {
    }

    /** 商品として登録するときの入力（画面の名前のまま）。画面の値は文字列で受け、ここで検査する。 */
    public record 商品の指定(String category, String saleUnit, String temperatureZone, String taxType,
            String taxRateType, String rounding, String retailUnitPrice) {

        static 商品の指定 初期値() {
            return new 商品の指定("加工品", "個数売り", "冷蔵", "外税", "軽減税率", "切り捨て", "");
        }

        商品の指定 単価を入れる(String 単価) {
            return new 商品の指定(category, saleUnit, temperatureZone, taxType, taxRateType, rounding,
                    Objects.requireNonNullElse(単価, ""));
        }

        取扱の指定 取扱() {
            return new 取扱の指定(category, 選ぶ(販売単位.class, saleUnit, "販売単位"), temperatureZone);
        }

        課税の指定 課税() {
            return new 課税の指定(選ぶ(税区分.class, taxType, "税区分"), 選ぶ(税率区分.class, taxRateType, "税率区分"),
                    選ぶ(円未満の丸め方.class, rounding, "円未満の丸め"));
        }

        金額 単価() {
            try {
                return new 金額(Long.parseLong(Objects.requireNonNullElse(retailUnitPrice, "").strip()));
            } catch (NumberFormatException 誤り) {
                throw new 業務ルール違反("単価は 1 円以上の整数で入力してください", 誤り);
            }
        }

        private static <E extends Enum<E>> E 選ぶ(Class<E> 種類, String 値, String 項目) {
            return Arrays.stream(種類.getEnumConstants()).filter(候補 -> 候補.name().equals(値)).findFirst()
                    .orElseThrow(() -> new 業務ルール違反(項目 + "を選んでください"));
        }
    }
}
