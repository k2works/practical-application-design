package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.EC出荷の記録;
import com.example.salesmanagement.ecorder.application.出荷済の配送番号の照会;
import com.example.salesmanagement.ecorder.application.配送番号の訂正;
import com.example.salesmanagement.ecorder.application.配送依頼の出力;
import com.example.salesmanagement.ecorder.application.梱包の照会;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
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

    private static final String 戻り先 = "redirect:/ec-deliveries";

    private final 梱包の照会 梱包;
    private final 配送依頼の出力 出力;
    private final EC出荷の記録 記録;
    private final 配送番号の訂正 訂正;
    private final 出荷済の配送番号の照会 出荷済;

    public EC配送画面(梱包の照会 梱包, 配送依頼の出力 出力, EC出荷の記録 記録, 配送番号の訂正 訂正, 出荷済の配送番号の照会 出荷済) {
        this.梱包 = 梱包;
        this.出力 = 出力;
        this.記録 = 記録;
        this.訂正 = 訂正;
        this.出荷済 = 出荷済;
    }

    /** 出荷を記録する前の、配送番号の見比べ（まだ記録していない）。フラッシュ属性で次の表示に渡すので、直列化できる形にする。 */
    public record 配送番号の確認(String 注文番号, String 配送番号) implements java.io.Serializable {
    }

    @GetMapping
    public String 開く(Model model) {
        model.addAttribute("packing", 梱包.梱包());
        model.addAttribute("exported", 出力.出力済みの注文());
        model.addAttribute("shipped", 出荷済.一覧());
        return "ecorder/ec-deliveries";
    }

    /** 入力した配送番号を、送り状の控えと見比べてもらうために、記録の前に一度見せる（取り違えの防止。G13）。 */
    @PostMapping("/{number}/confirm")
    public String 確認に回す(@PathVariable("number") String 番号,
            @RequestParam(name = "trackingNumber", defaultValue = "") String 配送番号の入力, RedirectAttributes 次の表示) {
        try {
            配送番号 入力 = new 配送番号(配送番号の入力);
            new EC注文番号(番号);
            次の表示.addFlashAttribute("confirm", new 配送番号の確認(番号, 入力.値()));
        } catch (業務ルール違反 違反) {
            次の表示.addFlashAttribute("error", 違反.getMessage());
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
            次の表示.addFlashAttribute("error", 違反.getMessage());
        }
        return 戻り先;
    }

    /** 既定は、まだ出していない注文だけ。`all=true`（再出力）を明示したときだけ、出した注文も入れる。 */
    @GetMapping("/requests.csv")
    public ResponseEntity<byte[]> 配送依頼のCSVを出す(@RequestParam(name = "all", defaultValue = "false") boolean 再出力) {
        String csv = 配送依頼のCSV.作る(出力.出力する(再出力));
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
            次の表示.addFlashAttribute("error", 違反.getMessage());
        }
        return 戻り先;
    }
}
