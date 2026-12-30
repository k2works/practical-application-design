package com.example.productionmanagement.demand.application;

import com.example.productionmanagement.demand.domain.予測の検証;
import com.example.productionmanagement.demand.domain.予測の版;
import com.example.productionmanagement.demand.domain.予測ファイル;
import com.example.productionmanagement.demand.domain.需要計画リポジトリ;
import com.example.productionmanagement.master.domain.製品の対応リポジトリ;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** X 社の販売予測ファイルを取り込む（US-40）。 */
@Service
public class 販売予測の取込 {

    /** 読み替えに使うマスタ。 */
    @org.springframework.stereotype.Component
    public record 照合のマスタ(製品の対応リポジトリ 対応, 製品リポジトリ 製品, 顧客リポジトリ 顧客) {
    }

    private final 照合のマスタ マスタ;
    private final 需要計画リポジトリ 保管庫;
    private final Clock clock;

    public 販売予測の取込(照合のマスタ マスタ, 需要計画リポジトリ 保管庫, Clock clock) {
        this.マスタ = マスタ;
        this.保管庫 = 保管庫;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 顧客一覧 顧客() {
        return マスタ.顧客().すべての顧客();
    }

    /** 誤りが 1 行でもあれば、何も登録せずに、結果だけを返す。 */
    @Transactional
    public 予測の検証 取り込む(顧客コード 顧客, 予測ファイル ファイル, 確定要求ID 要求) {
        マスタ.顧客().すべての顧客().値().stream().filter(一つ -> 一つ.コード().equals(顧客)).findFirst()
                .orElseThrow(() -> new 業務ルール違反("顧客を選んでください"));
        予測の検証 検証 = 予測の検証.確かめる(ファイル, new 予測の検証.照合先(
                マスタ.対応().顧客の対応(顧客), マスタ.製品().すべての製品(), LocalDate.now(clock)));
        if (検証.取り込める() && !保管庫.予測を登録する(new 予測の版(顧客, ファイル.名前(), 検証.明細(), 要求))) {
            throw new 登録済み("この画面からは、すでに取り込んでいます。画面を開き直してから、もう一度取り込んでください");
        }
        return 検証;
    }
}
