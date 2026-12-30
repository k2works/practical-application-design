package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の要約;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送依頼出力リポジトリ;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 配送依頼のデータを求める（US-39）。出荷指示済の注文 1 件が 1 行。届け先（氏名・電話・配送先）は個人情報なので、
 * 出力したことを監査に残す（件数だけ。届け先は残さない）。
 * 配送業者への二重の依頼を防ぐため（G11）、出力した注文を記録し、次からは既定で除く。出し直すのは、再出力を明示したときだけ。
 */
@Service
public class 配送依頼の出力 {

    private static final String 対象表 = "EC注文データ";

    private final EC注文リポジトリ 注文一覧;
    private final 梱包の照会 梱包;
    private final 配送依頼出力リポジトリ 出力一覧;
    private final 監査の記録 監査;

    public 配送依頼の出力(EC注文リポジトリ 注文一覧, 梱包の照会 梱包, 配送依頼出力リポジトリ 出力一覧, 監査の記録 監査) {
        this.注文一覧 = 注文一覧;
        this.梱包 = 梱包;
        this.出力一覧 = 出力一覧;
        this.監査 = 監査;
    }

    /** まだ出力していない出荷指示済の注文だけを出す。 */
    @Transactional
    public 配送依頼の一覧 出力する() {
        return 出して記録する(false, Set.of());
    }

    /** 再出力（すでに出した注文も入れる）を明示したときは、出荷指示済のすべてを出す。 */
    @Transactional
    public 配送依頼の一覧 出力する(boolean 再出力) {
        return 出して記録する(再出力, Set.of());
    }

    /** 再出力を、指定した注文だけにする（出した注文のうち 1 件だけ出し直すとき、ほかの注文を二重に依頼しない）。空なら、すべて。 */
    @Transactional
    public 配送依頼の一覧 出力する(boolean 再出力, Set<EC注文番号> 指定) {
        return 出して記録する(再出力, 指定);
    }

    private 配送依頼の一覧 出して記録する(boolean 再出力, Set<EC注文番号> 指定) {
        // 同時に出しても、同じ注文を二重に出さないよう、出力を直列にしてから、出力済みを読む
        注文一覧.配送依頼の出力を押さえる();
        List<EC注文番号> 対象 = 出荷指示済の番号().stream().filter(番号 -> 指定.isEmpty() || 指定.contains(番号)).toList();
        Set<EC注文番号> 出力済み = Set.copyOf(出力一覧.出力済み(対象).並び());
        List<EC注文番号> 出す = 対象.stream().filter(番号 -> 再出力 || !出力済み.contains(番号)).toList();

        List<EC注文> 注文 = new ArrayList<>();
        出す.forEach(番号 -> 注文一覧.探す(番号).ifPresent(注文::add));
        List<梱包の注文> 梱包の注文一覧 = 梱包.梱包にする(注文);
        List<配送依頼の行> 行 = new ArrayList<>();
        for (int i = 0; i < 注文.size(); i++) {
            行.add(行にする(注文.get(i), 梱包の注文一覧.get(i)));
        }
        出力一覧.記録する(出す);
        監査.記録する(監査操作.閲覧, new 記録の対象(対象表, "配送依頼"),
                "配送依頼のデータを" + (再出力 ? "再出力した" : "出力した") + "（" + 行.size() + " 件）");
        return new 配送依頼の一覧(行);
    }

    /** 出荷指示済の注文のうち、すでに配送依頼のデータに入れたものの番号（画面に「出力済」と示す）。 */
    @Transactional(readOnly = true)
    public Set<String> 出力済みの注文() {
        return 出力一覧.出力済み(出荷指示済の番号()).並び().stream().map(EC注文番号::値).collect(Collectors.toUnmodifiableSet());
    }

    private List<EC注文番号> 出荷指示済の番号() {
        return 注文一覧.要約の一覧().絞る(EC注文の状態.出荷指示済).要約().map(EC注文の要約::番号).toList();
    }

    private 配送依頼の行 行にする(EC注文 注文, 梱包の注文 一件) {
        return new 配送依頼の行(注文.番号().値(), 一件.配送方法の名前(), 注文.内容().顧客().氏名(),
                注文.内容().顧客().電話番号().map(電話番号::値).orElse(""), 注文.内容().配送先(), 一件.品目());
    }
}
