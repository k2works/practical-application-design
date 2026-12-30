package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.EC出荷の記録;
import com.example.salesmanagement.ecorder.application.取り消された出荷指示の照会;
import com.example.salesmanagement.ecorder.application.配送番号の訂正;
import com.example.salesmanagement.ecorder.application.配送依頼の出力;
import com.example.salesmanagement.ecorder.application.梱包の照会;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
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
 * S-26 配送依頼・出荷の記録（US-39）。出荷指示済の注文の配送依頼を CSV で出し、配送業者が決まったら配送番号を入れて出荷を記録する。
 * 誤りも成功も PRG で、結果の文はフラッシュ属性で次の表示に渡す。
 */
@Controller
@RequestMapping("/ec-deliveries")
public class EC配送画面 {

    private static final String 誤り = "error";
    private static final String 戻り先 = "redirect:/ec-deliveries";

    private final 梱包の照会 梱包;
    private final 配送依頼の出力 出力;
    private final EC出荷の記録 記録;
    private final 配送番号の訂正 訂正;
    private final 取り消された出荷指示の照会 取り消された指示;

    // 画面が使う処理（照会 2・出力 1・記録 1・訂正 1）を、コンストラクタで受けるだけ。値の引数ではないので、数の上限は当てない
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public EC配送画面(梱包の照会 梱包, 配送依頼の出力 出力, EC出荷の記録 記録, 配送番号の訂正 訂正,
            取り消された出荷指示の照会 取り消された指示) {
        this.梱包 = 梱包;
        this.出力 = 出力;
        this.記録 = 記録;
        this.訂正 = 訂正;
        this.取り消された指示 = 取り消された指示;
    }

    /** 出荷を記録する前の、配送番号の見比べ（まだ記録していない）。フラッシュ属性で次の表示に渡すので、直列化できる形にする。 */
    public record 配送番号の確認(String 注文番号, String 配送番号, String 届け先氏名, String 品目) implements java.io.Serializable {
    }

    @GetMapping
    public String 開く(@RequestParam(name = "q", defaultValue = "") String 検索語, Model model) {
        model.addAttribute("packing", 梱包.梱包());
        model.addAttribute("exported", 出力.出力済みの注文());
        model.addAttribute("shipped", 訂正.出荷済の配送番号(検索語).並び());
        model.addAttribute("query", 検索語.strip());
        model.addAttribute("cancelled", 取り消された指示.取り消された出荷指示());
        return "ecorder/ec-deliveries";
    }

    /** 入力した配送番号を、送り状の控えと見比べてもらうために、記録の前に一度見せる（取り違えの防止。G13）。 */
    @PostMapping("/{number}/confirm")
    public String 確認に回す(@PathVariable("number") String 番号,
            @RequestParam(name = "trackingNumber", defaultValue = "") String 配送番号の入力, RedirectAttributes 次の表示) {
        try {
            配送番号 入力 = new 配送番号(配送番号の入力);
            var 内容 = 梱包.確認の内容(new EC注文番号(番号));
            次の表示.addFlashAttribute("confirm", new 配送番号の確認(番号, 入力.値(), 内容.届け先氏名(), 内容.品目()));
        } catch (業務ルール違反 違反) {
            次の表示.addFlashAttribute(誤り, 違反.getMessage());
        }
        return 戻り先;
    }

    /** 出荷を記録した注文の配送番号を訂正する（元の番号は記録に残る）。 */
    @PostMapping("/{number}/correct")
    public String 訂正する(@PathVariable("number") String 番号,
            @RequestParam(name = "trackingNumber", defaultValue = "") String 配送番号の入力, RedirectAttributes 次の表示) {
        try {
            訂正.訂正する(new EC注文番号(番号), new 配送番号(配送番号の入力));
            次の表示.addFlashAttribute("message", "配送番号を訂正しました（" + 番号 + "）");
        } catch (業務ルール違反 違反) {
            次の表示.addFlashAttribute(誤り, 違反.getMessage());
        }
        return 戻り先;
    }

    /**
     * 既定は、まだ出していない注文だけ。`all=true`（再出力）を明示したときだけ、出した注文も入れる。`order` を付けると、その注文だけ。
     * 出力の記録（追記のみ・取り消せない）が増える操作なので、POST（CSRF の保護つき）にする。GET では記録が増えない。
     */
    @PostMapping("/requests.csv")
    public ResponseEntity<byte[]> 配送依頼のCSVを出す(@RequestParam(name = "all", defaultValue = "false") boolean 再出力,
            @RequestParam(name = "order", required = false) List<String> 指定) {
        Set<EC注文番号> 注文;
        try {
            注文 = 指定 == null ? Set.of() : 指定.stream().map(EC注文番号::new).collect(Collectors.toUnmodifiableSet());
        } catch (業務ルール違反 違反) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE, "text/plain;charset=UTF-8")
                    .body(違反.getMessage().getBytes(StandardCharsets.UTF_8));
        }
        String csv = 配送依頼のCSV.作る(出力.出力する(再出力, 注文));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "text/csv;charset=UTF-8")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"delivery_requests.csv\"")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/{number}/ship")
    public String 出荷を記録する(@PathVariable("number") String 番号,
            @RequestParam(name = "trackingNumber", defaultValue = "") String 配送番号の入力, RedirectAttributes 次の表示) {
        try {
            記録.出荷する(new EC注文番号(番号), new 配送番号(配送番号の入力));
            次の表示.addFlashAttribute("message", "出荷を記録しました（" + 番号 + "）");
        } catch (業務ルール違反 違反) {
            次の表示.addFlashAttribute(誤り, 違反.getMessage());
        }
        return 戻り先;
    }
}
