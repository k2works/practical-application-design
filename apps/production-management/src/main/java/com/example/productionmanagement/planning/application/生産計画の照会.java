package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.完了工順一覧;
import com.example.productionmanagement.planning.domain.計画の版;
import java.util.List;
import java.util.stream.Stream;
import com.example.productionmanagement.planning.domain.計画差分;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.出来高一覧;
import com.example.productionmanagement.planning.domain.出来高の照会;
import java.util.Optional;
import com.example.productionmanagement.planning.domain.計画行;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.出荷期限一覧;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.版一覧;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 週の計画の照会。 */
@Service
public class 生産計画の照会 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 生産計画リポジトリ 計画の保管庫;
    private final Clock 時計;
    private final 出来高の照会 出来高;

    public 生産計画の照会(
            生産ロットリポジトリ ロットの保管庫, 生産計画リポジトリ 計画の保管庫, Clock 時計, 出来高の照会 出来高) {
        this.ロットの保管庫 = ロットの保管庫;
        this.計画の保管庫 = 計画の保管庫;
        this.時計 = 時計;
        this.出来高 = 出来高;
    }

    public 対象週 今週() {
        return new 対象週(LocalDate.now(時計));
    }

    @Transactional(readOnly = true)
    public ロット一覧 週のロット(対象週 週) {
        return ロットの保管庫.週のロット(週);
    }

    @Transactional(readOnly = true)
    public int 処置待ちの件数() {
        return ロットの保管庫.処置待ちのロット().値().size();
    }

    @Transactional(readOnly = true)
    public ロット一覧 予定のないロット() {
        return ロットの保管庫.予定のないロット();
    }

    /** この週より前の予定のまま、作り終えていないロット。 */
    @Transactional(readOnly = true)
    public ロット一覧 持ち越しロット(対象週 週) {
        ロット一覧 未完成 = ロットの保管庫.未完成のロット();
        完了工順一覧 終わった = 出来高.終わった工順(
                未完成.値().stream().map(生産ロット::番号).toList());
        return new ロット一覧(未完成.値().stream()
                .filter(ロット -> ロット.持ち越している(週, 終わった.ロットの(ロット.番号())))
                .toList());
    }

    @Transactional(readOnly = true)
    public 完了工順一覧 終わった工順(ロット一覧 ロット) {
        return 出来高.終わった工順(ロット.値().stream().map(生産ロット::番号).toList());
    }

    @Transactional(readOnly = true)
    public 出荷期限一覧 出荷期限() {
        return ロットの保管庫.未完成ロットの出荷期限();
    }

    /** 版の行は確定した時点の写し。製品と工程は、後から変わらないのでロットから引く。 */
    @Transactional(readOnly = true)
    public Optional<版の中身> 版の中身(対象週 週, int 番号) {
        版一覧 版 = 計画の保管庫.すべての版(週);
        return 版.版(番号).map(一つ -> 中身(一つ, 版.差分(番号)));
    }

    private 版の中身 中身(計画の版 版, 計画差分 差分) {
        Stream<ロット番号> 載っている = 版.行().値().stream().map(計画行::ロット番号);
        Stream<ロット番号> 違う = 差分.値().stream().map(行 -> 行.対象().ロット番号());
        return new 版の中身(版, 差分, ロットの保管庫.まとめて読む(Stream.concat(載っている, 違う).distinct().toList()));
    }

    /** 予定に届かずに終わった工程のある、作りかけのロット。週を問わない。 */
    @Transactional(readOnly = true)
    public ロット一覧 一部完了のロット() {
        ロット一覧 未完成 = ロットの保管庫.未完成のロット();
        出来高一覧 一覧 = 出来高.出来高(未完成.値().stream().map(生産ロット::番号).toList());
        return new ロット一覧(未完成.値().stream().filter(ロット -> 一覧.残数(ロット) > 0 && !ロット.工程().手直しがある()).toList());
    }

    /** 1 個もできていないロットは、分ける残りがないので、取り消すか続行する。 */
    @Transactional(readOnly = true)
    public boolean 分けられる(生産ロット ロット) {
        return 出来高.出来高(List.of(ロット.番号())).できた数(ロット) > 0;
    }

    @Transactional(readOnly = true)
    public boolean 続行できる(生産ロット ロット) {
        return 出来高.続行できる工順(ロット).isPresent();
    }

    @Transactional(readOnly = true)
    public 版一覧 版(対象週 週) {
        return 計画の保管庫.すべての版(週);
    }
}
