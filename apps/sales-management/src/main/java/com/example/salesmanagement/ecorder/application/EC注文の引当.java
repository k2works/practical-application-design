package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC引当の行の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.名寄せリポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EC 注文 1 件の引当と出荷指示（US-38）。同じ注文への操作は、注文の排他で直列にし、鍵を取ったあとで状態を読み直す。
 * 引当の対象は、取込済か引当待ちで、顧客を結んだ注文だけ。足りなければ引当待ち（何も引き当てない）。
 * 監査には、注文番号だけを残す。
 */
@Service
public class EC注文の引当 {

    private static final String 対象表 = "EC注文データ";

    private final EC注文リポジトリ 注文一覧;
    private final 名寄せリポジトリ 名寄せ;
    private final 在庫の手配 手配;
    private final 監査の記録 監査;

    public EC注文の引当(EC注文リポジトリ 注文一覧, 名寄せリポジトリ 名寄せ, 在庫の手配 手配, 監査の記録 監査) {
        this.注文一覧 = 注文一覧;
        this.名寄せ = 名寄せ;
        this.手配 = 手配;
        this.監査 = 監査;
    }

    @Transactional
    public EC引当の結果 引き当てる(EC注文番号 番号) {
        注文一覧.押さえる(番号);
        EC注文 注文 = 注文(番号);
        boolean 結んだ = 名寄せ.履歴(番号).現在の統合先().isPresent();
        EC引当の行の一覧 行 = 手配.行(注文, 結んだ);
        if (!手配.足りる(行)) {
            return 引当待ちにする(注文);
        }
        手配.引き当てる(番号, 行);
        注文一覧.状態を記録する(番号, 注文.引き当てる().状態());
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号.値()), "EC 注文を引き当てた");
        return EC引当の結果.引当済;
    }

    @Transactional
    public void 出荷を指示する(EC注文番号 番号) {
        注文一覧.押さえる(番号);
        注文一覧.状態を記録する(番号, 注文(番号).出荷を指示する().状態());
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号.値()), "EC 注文の出荷を指示した");
    }

    /**
     * 足りると見たあとで在庫が足りなくなった注文を、引当待ちにする（別の取引。引当を試した取引は戻っている）。
     * 取込済でなければ、状態は変えない（すでに引当待ち、または引き当てられない状態）。
     */
    @Transactional
    public EC引当の結果 引当待ちにする(EC注文番号 番号) {
        注文一覧.押さえる(番号);
        return 引当待ちにする(注文(番号));
    }

    private EC引当の結果 引当待ちにする(EC注文 注文) {
        if (注文.状態().進められる(EC注文の状態.引当待ち)) {
            注文一覧.状態を記録する(注文.番号(), 注文.引当待ちにする().状態());
            監査.記録する(監査操作.更新, new 記録の対象(対象表, 注文.番号().値()), "EC 注文は、在庫が足りず引当待ち");
        }
        return EC引当の結果.引当待ち;
    }

    private EC注文 注文(EC注文番号 番号) {
        return 注文一覧.探す(番号).orElseThrow(() -> new 業務ルール違反("EC 注文が見つかりません"));
    }
}
