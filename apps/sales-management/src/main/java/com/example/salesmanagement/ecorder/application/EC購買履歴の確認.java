package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC出荷;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.名寄せリポジトリ;
import com.example.salesmanagement.shared.EC購買履歴の照会;
import com.example.salesmanagement.shared.購買の記録;
import com.example.salesmanagement.shared.購買履歴;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 顧客の EC 購買履歴（G5・決定 2）。名寄せをたどり、いまその顧客に結んでいる、出荷済の注文だけを出す。
 * EC の売上には顧客番号を書かないので、解除したらこの履歴から外れる。販売日は出荷した日、金額は EC 明細の金額（税込の行合計）。
 */
@Service
public class EC購買履歴の確認 implements EC購買履歴の照会 {

    private final 名寄せリポジトリ 名寄せ;
    private final EC注文リポジトリ 注文一覧;
    private final EC出荷リポジトリ 出荷一覧;
    private final 商品の見せ方 見せ方;

    EC購買履歴の確認(名寄せリポジトリ 名寄せ, EC注文リポジトリ 注文一覧, EC出荷リポジトリ 出荷一覧, 商品の見せ方 見せ方) {
        this.名寄せ = 名寄せ;
        this.注文一覧 = 注文一覧;
        this.出荷一覧 = 出荷一覧;
        this.見せ方 = 見せ方;
    }

    @Override
    @Transactional(readOnly = true)
    public 購買履歴 照会する(顧客番号 顧客番号, int 件数) {
        Map<EC注文番号, EC注文> 出荷済 = 出荷済の注文(顧客番号);
        List<購買の記録> 記録 = 出荷一覧.まとめて探す(List.copyOf(出荷済.keySet())).stream()
                .flatMap(出荷 -> 行にする(出荷済.get(出荷.注文()), 出荷))
                .sorted(Comparator.comparing(購買の記録::販売日).reversed())
                .limit(件数)
                .toList();
        return new 購買履歴(記録);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean 購買がある(顧客番号 顧客番号) {
        Map<EC注文番号, EC注文> 出荷済 = 出荷済の注文(顧客番号);
        return !出荷一覧.まとめて探す(List.copyOf(出荷済.keySet())).isEmpty();
    }

    /** いま結んでいる注文のうち、出荷済のもの。注文は、件数によらず、まとめて読む。 */
    private Map<EC注文番号, EC注文> 出荷済の注文(顧客番号 顧客) {
        List<EC注文番号> 番号 = 名寄せ.統合している注文(顧客).並び();
        Map<EC注文番号, EC注文> 結果 = new LinkedHashMap<>();
        注文一覧.まとめて探す(番号).stream().filter(注文 -> 注文.状態().出荷後()).forEach(注文 -> 結果.put(注文.番号(), 注文));
        return 結果;
    }

    private Stream<購買の記録> 行にする(EC注文 注文, EC出荷 出荷) {
        return 見せ方.見せる(注文.内容().明細().明細().toList()).stream()
                .map(行 -> new 購買の記録(出荷.出荷日時().toLocalDate(), 行.商品名().orElse(行.EC商品コード()),
                        Integer.toString(行.数量()), 行.金額()));
    }
}
