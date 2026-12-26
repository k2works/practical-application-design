package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.納品先の内容;
import com.example.productionmanagement.master.domain.納品先一覧;
import com.example.productionmanagement.master.domain.顧客の内容;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 顧客の発注条件と納品先を変える（US-03）。変更の前後の値は、DB が変更履歴に残す。登録済みの受注の納期は変わらない。 */
@Service
public class 顧客の変更 {

    private final 顧客リポジトリ 保管庫;

    public 顧客の変更(顧客リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional
    public void 変更する(顧客コード コード, 顧客の内容 内容, int 既定の番号, int 開いたときの版) {
        if (納品先(コード).探す(既定の番号).isEmpty()) {
            throw new 業務ルール違反("既定の納品先を選んでください");
        }
        先に変えられていないことを確かめる(保管庫.内容を変える(コード, 内容, 既定の番号, 開いたときの版));
    }

    /** 版を進めてから番号を決めるので、同時に足しても番号は重ならない。 */
    @Transactional
    public void 納品先を足す(顧客コード コード, 納品先の内容 内容, int 開いたときの版) {
        先に変えられていないことを確かめる(保管庫.版を進める(コード, 開いたときの版));
        保管庫.納品先を足す(コード, 納品先(コード).次に足す(内容));
    }

    @Transactional
    public void 納品先を変える(顧客コード コード, 納品先 納品先, int 開いたときの版) {
        先に変えられていないことを確かめる(保管庫.版を進める(コード, 開いたときの版));
        保管庫.納品先を変える(コード, 納品先);
    }

    private 納品先一覧 納品先(顧客コード コード) {
        return 保管庫.すべての顧客().選ぶ(コード).納品先();
    }

    private static void 先に変えられていないことを確かめる(boolean 変えた) {
        if (!変えた) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめて、もう一度入力してください");
        }
    }
}
