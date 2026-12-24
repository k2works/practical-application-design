package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.原料の使用;
import com.example.salesmanagement.stock.domain.原料の使用の一覧;
import com.example.salesmanagement.stock.domain.製造使用の明細;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 完成入庫の入力が、在庫を管理する商品と選べる保管場所を指しているかを確かめ、使う原料を先入先出で計画する。
 */
@Service
public class 完成入庫の検査 {

    private final 商品リポジトリ 商品一覧;
    private final 入荷リポジトリ 保管場所一覧;
    private final 引当の記録 引当記録;

    public 完成入庫の検査(商品リポジトリ 商品一覧, 入荷リポジトリ 保管場所一覧, 引当の記録 引当記録) {
        this.商品一覧 = 商品一覧;
        this.保管場所一覧 = 保管場所一覧;
        this.引当記録 = 引当記録;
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
        return 使う原料.使用().stream().flatMap(使用 -> 計画する(使用).stream()).toList();
    }

    private List<製造使用の明細> 計画する(原料の使用 使用) {
        引当の見込み 見込み = 引当記録.見込む(使用.原料(), 使用.数量());
        if (!見込み.確定できる()) {
            throw new 業務ルール違反(見込み.商品名() + "の原料が足りません。不足は " + 見込み.不足数量() + " です");
        }
        return 見込み.計画().明細().明細().stream()
                .map(明細 -> new 製造使用の明細(使用.原料(), 明細.ロット(), 明細.数量())).toList();
    }
}
