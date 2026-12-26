package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.生産ロット状態;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.production.domain.工程実績一覧;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.quality.domain.検査リポジトリ;
import com.example.productionmanagement.quality.domain.検査待ち;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査を待っているロットと、済んだ検査の照会。 */
@Service
public class 検査の照会 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 工程実績リポジトリ 実績の保管庫;
    private final 検査リポジトリ 検査の保管庫;

    public 検査の照会(生産ロットリポジトリ ロットの保管庫, 工程実績リポジトリ 実績の保管庫, 検査リポジトリ 検査の保管庫) {
        this.ロットの保管庫 = ロットの保管庫;
        this.実績の保管庫 = 実績の保管庫;
        this.検査の保管庫 = 検査の保管庫;
    }

    @Transactional(readOnly = true)
    public List<検査待ち> 検査待ちのロット() {
        ロット一覧 ロット = ロットの保管庫.仕上完了のロット();
        工程実績一覧 実績 = 実績の保管庫.完了の実績(ロット.値().stream().map(生産ロット::番号).toList());
        return ロット.値().stream().map(一つ -> 検査待ち.作る(一つ, 実績)).toList();
    }

    /** 検査を待っているか、検査を終えたロット。それより前のロットは空にする。 */
    @Transactional(readOnly = true)
    public Optional<検査待ち> 検査するロット(ロット番号 番号) {
        return ロットの保管庫.読む(番号)
                .filter(ロット -> ロット.状態() == 生産ロット状態.仕上完了 || ロット.状態() == 生産ロット状態.処置待ち
                        || ロット.状態() == 生産ロット状態.検査済)
                .map(ロット -> 検査待ち.作る(ロット, 実績の保管庫.完了の実績(List.of(番号))));
    }

    /** 不合格があって、処置が決まっていないロットの検査。 */
    @Transactional(readOnly = true)
    public List<検査> 処置待ちの検査() {
        return ロットの保管庫.処置待ちのロット().値().stream()
                .flatMap(ロット -> 検査の保管庫.ロットの検査(ロット.番号()).stream())
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<検査> 済んだ検査(ロット番号 番号) {
        boolean 再検査待ち = ロットの保管庫.読む(番号)
                .map(ロット -> ロット.状態() == 生産ロット状態.仕上完了)
                .orElse(false);
        return 再検査待ち ? Optional.empty() : 検査の保管庫.ロットの検査(番号);
    }
}
