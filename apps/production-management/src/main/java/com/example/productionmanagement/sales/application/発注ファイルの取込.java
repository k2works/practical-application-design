package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客一覧;
import com.example.productionmanagement.sales.domain.取込の履歴一覧;
import com.example.productionmanagement.sales.domain.取込の明細一覧;
import com.example.productionmanagement.sales.domain.取込の検証;
import com.example.productionmanagement.sales.domain.取込の結果;
import com.example.productionmanagement.sales.domain.取込リポジトリ;
import com.example.productionmanagement.sales.domain.取込方式;
import com.example.productionmanagement.sales.domain.取込済みの行一覧;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.発注ファイル;
import com.example.productionmanagement.sales.domain.発注ファイル取込;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 発注ファイルを確かめて、受注にする（UC-02）。検証は何も保存せず、確定のときに同じファイルを確かめ直す。 */
@Service
public class 発注ファイルの取込 {

    private final 取込の照合 照合;
    private final 受注リポジトリ 受注の保管庫;
    private final 取込リポジトリ 取込の保管庫;
    private final 監査の記録 監査;

    public 発注ファイルの取込(取込の照合 照合, 受注リポジトリ 受注の保管庫,
            取込リポジトリ 取込の保管庫, 監査の記録 監査) {
        this.照合 = 照合;
        this.受注の保管庫 = 受注の保管庫;
        this.取込の保管庫 = 取込の保管庫;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 顧客一覧 顧客() {
        return 照合.週次発注の顧客();
    }

    @Transactional(readOnly = true)
    public 取込の履歴一覧 履歴(顧客コード 顧客) {
        return 取込の保管庫.履歴(顧客);
    }

    @Transactional(readOnly = true)
    public 発注ファイルの確認 確かめる(顧客コード コード, 発注ファイル ファイル) {
        取込の検証 検証 = 照合.確かめる(照合.週次発注の顧客().選ぶ(コード), ファイル);
        取込の明細一覧 明細 = 検証.明細();
        boolean 同じ発注日 = !明細.値().isEmpty() && 取込の保管庫.発注日の取込がある(コード, 明細.発注日());
        取込済みの行一覧 済み = 同じ発注日 ? 取込の保管庫.取込済みの行(コード, 明細.発注日())
                : new 取込済みの行一覧(List.of());
        return new 発注ファイルの確認(検証, 取込の保管庫.取込済み(コード, ファイル.ハッシュ()), 同じ発注日,
                明細.未登録の行(済み), 明細.数量の違う行(済み));
    }

    @Transactional
    public 取込の結果 確定する(顧客コード コード, 発注ファイル ファイル, 確定要求ID 要求, 取込方式 方式) {
        // 同じ顧客の確定を順に並べる。調べてから登録するまでの間に、別の取込が入らないようにする。
        取込の保管庫.顧客を押さえる(コード);
        return 取込の保管庫.要求の取込(要求)
                .map(前回 -> 同じ内容の(前回, ファイル))
                .orElseGet(() -> 登録する(コード, ファイル, 要求, 方式));
    }

    private static 取込の結果 同じ内容の(取込の結果 前回, 発注ファイル ファイル) {
        if (!前回.ハッシュ().equals(ファイル.ハッシュ())) {
            throw 登録済み.違う内容();
        }
        return 前回;
    }

    private 取込の結果 登録する(顧客コード コード, 発注ファイル ファイル, 確定要求ID 要求, 取込方式 方式) {
        顧客 顧客 = 照合.週次発注の顧客().選ぶ(コード);
        取込の明細一覧 明細 = 取り込む行(コード, ファイル, 照合.確かめる(顧客, ファイル), 方式);
        LocalDate 今日 = 照合.今日();
        受注 取り込んだ受注 = 受注.取り込む(受注の保管庫.受注番号を採番する(今日), 顧客, 今日, 明細);
        発注ファイル取込 取込 = new 発注ファイル取込(取込の保管庫.取込番号を採番する(今日), コード, ファイル.名前(),
                ファイル.ハッシュ(), 明細.発注日(), 方式, ファイル.行().値().size(), 明細.値().size(), 要求);
        if (!取込の保管庫.登録する(取込, 取り込んだ受注, 明細.値())) {
            throw new 登録済み("このファイルは、すでに取り込んでいます");
        }
        監査.確定した(new 監査の対象("発注ファイル取込履歴データ", 取込.番号().値()),
                "%s %d 行、受注 %s".formatted(取込.ファイル名(), 明細.値().size(), 取り込んだ受注.番号().値()));
        return new 取込の結果(取込.番号().値(), ファイル.ハッシュ(), 取り込んだ受注.番号().値(), 明細.値().size());
    }

    private 取込の明細一覧 取り込む行(顧客コード コード, 発注ファイル ファイル, 取込の検証 検証, 取込方式 方式) {
        if (取込の保管庫.取込済み(コード, ファイル.ハッシュ())) {
            throw new 登録済み("このファイルは、すでに取り込んでいます");
        }
        if (!検証.取り込める()) {
            throw new 業務ルール違反("誤りのある行があるので、取り込めません");
        }
        取込の明細一覧 明細 = 検証.明細();
        if (!取込の保管庫.発注日の取込がある(コード, 明細.発注日())) {
            return 明細;
        }
        if (方式 != 取込方式.差分のみ) {
            throw new 業務ルール違反("同じ発注日の取込があります。取り込むときは、差分のみ取込を選んでください");
        }
        取込の明細一覧 新しい行 = 明細.未登録の行(取込の保管庫.取込済みの行(コード, 明細.発注日()));
        if (新しい行.値().isEmpty()) {
            throw new 業務ルール違反("取り込む新しい行がありません");
        }
        return 新しい行;
    }
}
