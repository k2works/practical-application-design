package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.認可の照会;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.shared.画面の件数;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 役割で使える画面だけを並べるメニュー（UI 設計 5.1）。テンプレートから参照する。
 */
@Component("menu")
public class メニュー {

    /** 並びは、店舗のタブの順、専務の画面の順。 */
    private static final List<画面> 画面一覧 = List.of(
            new 画面("販売", "/retail-sales", 操作.店頭販売),
            new 画面("顧客", "/customers", 操作.顧客),
            new 画面("提案", "/proposals", 操作.提案),
            new 画面("後入力", "/retail-sales/backfill", 操作.後入力),
            new 画面("取消", "/retail-sales/cancel", 操作.販売の取消),
            new 画面("商品", "/products", 操作.商品の管理),
            new 画面("ギフトセット", "/gift-sets", 操作.商品の管理),
            new 画面("入荷", "/stock/arrivals/new", 操作.入荷の記録),
            new 画面("引当・出庫", "/stock/allocations/new", 操作.引当と出庫),
            new 画面("補充入庫", "/stock/productions/new", 操作.補充入庫),
            new 画面("棚卸", "/stock/stocktakes/new", 操作.棚卸),
            new 画面("在庫照会", "/stock/inventory", 操作.在庫照会),
            new 画面("期限の通知", "/stock/expiry-alerts", 操作.期限の通知),
            new 画面("期限の閾値", "/stock/expiry-thresholds", 操作.期限閾値の設定),
            new 画面("商品企画", "/product-plans", 操作.商品企画),
            new 画面("試作の記録", "/prototypes", 操作.試作の記録),
            new 画面("販売反応", "/sales-responses", 操作.販売反応),
            new 画面("EC 注文", "/ec-orders", 操作.EC注文),
            new 画面("EC 商品の対応", "/ec-product-mappings", 操作.EC注文),
            new 画面("顧客統合", "/ec-customers", 操作.顧客統合),
            new 画面("EC 出荷", "/ec-shipments", 操作.EC出荷),
            new 画面("EC 配送", "/ec-deliveries", 操作.EC出荷),
            new 画面("売上", "/sales-dashboard", 操作.売上の参照),
            new 画面("利用者・権限", "/users", 操作.利用者の管理),
            new 画面("監査ログ", "/audit-logs", 操作.監査ログの参照));

    private final 認可の照会 認可;
    private final List<画面の件数> 件数の口;

    public メニュー(認可の照会 認可, List<画面の件数> 件数) {
        this.認可 = 認可;
        this.件数の口 = List.copyOf(件数);
    }

    public String ログインID() {
        // メニューは認証が必要な画面にだけ出る。
        return Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
    }

    public List<項目> 項目() {
        List<画面> 使える画面 = 使える画面();
        Optional<画面> 現在の画面 = 現在の画面(使える画面);
        return 使える画面.stream()
                .map(画面 -> new 項目(画面.名前(), 画面.パス(), 現在の画面.filter(画面::equals).isPresent(), 件数(画面.パス())))
                .toList();
    }

    /** ログイン後に開く画面。使える画面がなければ空。 */
    Optional<String> 最初の画面() {
        return 使える画面().stream().findFirst().map(画面::パス);
    }

    private List<画面> 使える画面() {
        Set<操作> 使える操作 = 認可.使える操作(new ログインID(ログインID()));
        return 画面一覧.stream().filter(画面 -> 使える操作.contains(画面.操作())).toList();
    }

    /** 開いている URL に最も近い画面。 */
    private static Optional<画面> 現在の画面(List<画面> 候補) {
        HttpServletRequest 要求 = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        String パス = 要求.getRequestURI().substring(要求.getContextPath().length());
        return 候補.stream()
                .filter(画面 -> パス.equals(画面.パス()) || パス.startsWith(画面.パス() + "/"))
                .max(Comparator.comparingInt(画面 -> 画面.パス().length()));
    }

    /** 件数を添える画面の件数。添えない画面は 0。 */
    private int 件数(String パス) {
        String ログイン = ログインID();
        return 件数の口.stream().filter(口 -> 口.パス().equals(パス)).mapToInt(口 -> 口.件数(ログイン)).sum();
    }

    public record 項目(String 名前, String パス, boolean 現在, int 件数) {
    }

    private record 画面(String 名前, String パス, 操作 操作) {
    }
}
