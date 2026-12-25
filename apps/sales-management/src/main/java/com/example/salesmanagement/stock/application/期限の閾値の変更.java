package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.変更の種類;
import com.example.salesmanagement.shared.変更履歴の記録;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.stock.domain.期限の閾値の設定;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期限の閾値の変更（US-35）。経営（専務）と管理者だけが変えられる（認可は画面の権限）。
 * 変えたら、変更前後を変更履歴に残し、監査にも残す。0 以上でなければ断る。
 */
@Service
public class 期限の閾値の変更 {

    private static final String 表 = "期限閾値マスタ";

    private final 期限通知リポジトリ 通知;
    private final 変更履歴の記録 変更履歴;
    private final 監査の記録 監査;

    public 期限の閾値の変更(期限通知リポジトリ 通知, 変更履歴の記録 変更履歴, 監査の記録 監査) {
        this.通知 = 通知;
        this.変更履歴 = 変更履歴;
        this.監査 = 監査;
    }

    public 期限の閾値の設定 現在の設定() {
        return 通知.閾値を読む();
    }

    /** 温度帯と日数（画面の入力のまま）を受け取って、閾値を変える。変わらなければ何も残さない。 */
    @Transactional
    public void 変更する(String 温度帯の入力, String 日数の入力) {
        温度帯 温度 = 温度帯を読む(温度帯の入力);
        int 日数 = 日数を読む(日数の入力);
        期限の閾値の設定 変更前 = 通知.閾値を押さえて読む();
        期限の閾値の設定 変更後 = 変更前.変更する(温度, 日数);
        if (変更後.equals(変更前)) {
            return;
        }
        通知.閾値を変更する(温度, 日数);
        変更履歴.記録する(new 記録の対象(表, 温度.name()), 変更の種類.UPDATE, json(温度, 変更前.日数(温度)), json(温度, 日数));
        監査.記録する(監査操作.更新, new 記録の対象(表, 温度.name()),
                "期限の閾値 " + 温度 + ": " + 変更前.日数(温度) + " 日 → " + 日数 + " 日");
    }

    private static 温度帯 温度帯を読む(String 入力) {
        try {
            return 温度帯.valueOf(入力 == null ? "" : 入力.strip());
        } catch (IllegalArgumentException 原因) {
            throw new 業務ルール違反("温度帯を選んでください", 原因);
        }
    }

    private static int 日数を読む(String 入力) {
        try {
            return Integer.parseInt(入力 == null ? "" : 入力.strip());
        } catch (NumberFormatException 原因) {
            throw new 業務ルール違反("閾値は 0 以上の整数（日数）で入力してください", 原因);
        }
    }

    private static String json(温度帯 温度, int 日数) {
        return "{\"温度帯\":\"" + 温度 + "\",\"閾値日数\":" + 日数 + "}";
    }
}
