package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.取込の結果;
import com.example.salesmanagement.product.application.商品の一括登録;
import com.example.salesmanagement.product.application.登録の仕方;
import com.example.salesmanagement.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 商品を CSV で一括登録する画面（S-08、US-06）。
 */
@Controller
@RequestMapping("/products/import")
public class 商品取込画面 {

    private static final String 画面 = "product/import";

    private final 商品の一括登録 一括登録;

    public 商品取込画面(商品の一括登録 一括登録) {
        this.一括登録 = 一括登録;
    }

    @GetMapping
    public String 開く(@RequestParam(required = false) Integer registered, Model model) {
        model.addAttribute("registered", registered);
        model.addAttribute("header", 商品のCSV.見出し);
        return 画面;
    }

    /** 見出しだけのひな形。Excel が UTF-8 として開けるように、BOM を付ける。 */
    @GetMapping("/template")
    public ResponseEntity<byte[]> ひな形() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("products.csv").build().toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(("\uFEFF" + 商品のCSV.見出し + "\r\n").getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping
    public String 読み込む(
            @RequestParam(value = "file", required = false) MultipartFile ファイル,
            @RequestParam(value = "mode", defaultValue = "全部の行が正しいときだけ") 登録の仕方 仕方,
            Model model,
            RedirectAttributes 転送) {
        try {
            取込の結果 結果 = 一括登録.登録する(商品のCSV.読む(ファイル), 仕方);
            if (結果.誤り().ある()) {
                model.addAttribute("result", 結果);
                return 開く(null, model);
            }
            転送.addAttribute("registered", 結果.登録件数());
            return "redirect:/products/import";
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 開く(null, model);
        }
    }
}
