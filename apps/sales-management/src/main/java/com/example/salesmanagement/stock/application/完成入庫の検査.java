package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.先入先出の規則;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.原料の使用;
import com.example.salesmanagement.stock.domain.原料の使用の一覧;
import com.example.salesmanagement.stock.domain.引当ポリシー;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import com.example.salesmanagement.stock.domain.引当の計画;
import com.example.salesmanagement.stock.domain.製造使用の明細;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 完成入庫の入力が、在庫を管理する商品と選べる保管場所を指しているかを確かめ、使う原料を先入先出で計画する。
 */
@Service
public class 完成入庫の検査 {

    private final 商品リポジトリ 商品一覧;
    private final 入荷リポジトリ 保管場所一覧;
    private final 引当リポジトリ 引当一覧;
    private final Clock 時計;

    public 完成入庫の検査(商品リポジトリ 商品一覧, 入荷リポジトリ 保管場所一覧, 引当リポジトリ 引当一覧, Clock 時計) {
        this.商品一覧 = 商品一覧;
        this.保管場所一覧 = 保管場所一覧;
        this.引当一覧 = 引当一覧;
        this.時計 = 時計;
    }

    /** 作る完成品の商品を返す。商品か保管場所が違えば、業務ルール違反。 */
    public 入荷できる商品 確かめる(完成入庫の入力 入力) {
        入荷できる商品 商品 = 商品一覧.入荷できる商品を探す(入力.商品コード())
                .orElseThrow(() -> new 業務ルール違反("商品が無いか、在庫を管理しない商品は完成入庫できません"));
        if (!保管場所一覧.保管場所がある(new 保管場所(入力.保管場所コード()))) {
            throw new 業務ルール違反("保管場所を選んでください");
        }
        return 商品;
    }

    /** 原料ごとに、先入先出でロットを決める。1 つでも足りなければ、業務ルール違反。 */
    public List<製造使用の明細> 原料を計画する(原料の使用の一覧 使う原料) {
        LocalDate 今日 = LocalDate.now(時計);
        return 使う原料.使用().stream().flatMap(使用 -> 計画する(使用, 今日).stream()).toList();
    }

    private List<製造使用の明細> 計画する(原料の使用 使用, LocalDate 今日) {
        入荷できる商品 原料 = 商品一覧.入荷できる商品を探す(使用.原料())
                .orElseThrow(() -> new 業務ルール違反("在庫を管理しない商品は原料にできません"));
        引当の計画 計画 = 引当ポリシー.引き当てる(
                先入先出の規則.候補を選ぶ(引当一覧.期限内の候補を探す(使用.原料(), 今日), 今日), 使用.数量());
        if (!計画.確定できる()) {
            throw new 業務ルール違反(原料.名称() + "の原料が足りません。不足は " + 計画.不足数量() + " です");
        }
        return 計画.明細().明細().stream()
                .map(明細 -> new 製造使用の明細(使用.原料(), 明細.ロット(), 明細.数量())).toList();
    }
}
