package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロット状態;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.Service;

/** 完了の記録を直せるかを確かめて、直した行を作る（US-25）。元の行は変えない。検査した後の実績は直せない。 */
@Service
public class 実績の訂正 {

    private final 工程実績一覧 記録;
    private final 実績の履歴一覧 履歴;

    public 実績の訂正(工程実績一覧 記録, 実績の履歴一覧 履歴) {
        this.記録 = 記録;
        this.履歴 = 履歴;
    }

    public 工程実績 訂正する(生産ロット ロット, 訂正の依頼 依頼, 実績番号 新しい番号, LocalDateTime 今) {
        工程実績 元 = 元の実績(ロット, 依頼);
        直せることを確かめる(ロット, 元);
        if (!依頼.前の日も直せる() && !入力日(元).equals(今.toLocalDate())) {
            throw new 業務ルール違反("前の日の実績は、生産管理課だけが訂正できます");
        }
        数を確かめる(ロット, 元, 依頼);
        return new 工程実績(新しい番号, ロット.番号(), 元.工順(), 元.日時(), 依頼.内容(), 元.手直し());
    }

    /** 当日かどうかは、作業した日ではなく入力した日で数える（画面設計）。後から入れた実績も、入力した日のうちは直せる。 */
    private LocalDate 入力日(工程実績 元) {
        return 履歴.値().stream()
                .filter(行 -> 行.番号().equals(元.番号()))
                .map(行 -> 行.入力日時().toLocalDate())
                .findFirst()
                .orElseThrow();
    }

    public int 訂正前の数(生産ロット ロット, 訂正の依頼 依頼) {
        return 元の実績(ロット, 依頼).内容().加工数().値();
    }

    private 工程実績 元の実績(生産ロット ロット, 訂正の依頼 依頼) {
        return 記録.完了の行(ロット.番号(), 依頼.工順())
                .filter(実績 -> 実績.番号().equals(依頼.元().番号()))
                .findFirst()
                .orElseThrow(() -> new 登録済み("この実績は、すでに訂正されています。画面を開き直してください"));
    }

    private void 直せることを確かめる(生産ロット ロット, 工程実績 元) {
        boolean 検査の前 = ロット.状態() == 生産ロット状態.仕掛 || ロット.状態() == 生産ロット状態.仕上完了;
        if (!検査の前 || ロット.工程().手直しがある() && !最後の手直しである(ロット, 元)) {
            throw new 業務ルール違反("検査した後の実績は、訂正できません");
        }
    }

    private boolean 最後の手直しである(生産ロット ロット, 工程実績 元) {
        return ロット.状態() == 生産ロット状態.仕上完了
                && 記録.手直しの完了(ロット.番号(), 元.工順()).filter(元::equals).isPresent();
    }

    private void 数を確かめる(生産ロット ロット, 工程実績 元, 訂正の依頼 依頼) {
        int 期待 = 期待数量(ロット, 元);
        int 数 = 依頼.内容().加工数().値();
        if (数 == 0) {
            throw new 業務ルール違反("0 個への訂正は、できません");
        }
        後の工程と合うことを確かめる(ロット, 元, 数);
        工程実績一覧.加工数を確かめる(期待, 依頼.内容());
        if (数 > 期待 && 元.手直し()) {
            throw new 業務ルール違反("手直しの数より多くは、登録できません");
        }
        if (数 > 期待 && !依頼.超過を承知()) {
            throw new 超過の確認待ち(期待, 数 - 期待);
        }
    }

    /** 減らした結果が次の工程の完了より少なくなるときは、次の工程から先に直してもらう。 */
    private void 後の工程と合うことを確かめる(生産ロット ロット, 工程実績 元, int 数) {
        int 元の数 = 元.内容().加工数().値();
        if (元.手直し() || 数 >= 元の数) {
            return;
        }
        int 訂正後 = 記録.完了(ロット.番号(), 元.工順()).orElseThrow().内容().加工数().値() - 元の数 + 数;
        int 次 = 記録.完了(ロット.番号(), 元.工順() + 1).map(実績 -> 実績.内容().加工数().値()).orElse(0);
        if (訂正後 < 次) {
            throw new 業務ルール違反(
                    "後の工程が %d 個で完了しているので、それより少なくは訂正できません。後の工程から先に訂正してください".formatted(次));
        }
    }

    /** この行が受け持つ数。続行で行が分かれていれば、ほかの行の分を引く。 */
    public int 期待数量(生産ロット ロット, 工程実績 元) {
        if (元.手直し()) {
            return ロット.手直しの数(元.工順());
        }
        int ほかの行 = 記録.完了(ロット.番号(), 元.工順()).orElseThrow().内容().加工数().値() - 元.内容().加工数().値();
        return Math.max(0, 記録.期待数量(ロット, 元.工順()) - ほかの行);
    }
}
