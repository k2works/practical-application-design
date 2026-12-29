package com.example.productionmanagement.inventory.application;

import com.example.productionmanagement.inventory.domain.棚卸;
import com.example.productionmanagement.inventory.domain.棚卸リポジトリ;
import com.example.productionmanagement.inventory.domain.棚卸一覧;
import com.example.productionmanagement.inventory.domain.棚卸明細;
import com.example.productionmanagement.inventory.domain.棚卸明細一覧;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 棚卸を始め、実在庫を入力して、確定する（UC-11）。 */
@Service
public class 棚卸の実施 {

    private final 棚卸リポジトリ 棚卸の保管庫;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 棚卸の実施(棚卸リポジトリ 棚卸の保管庫, 監査の記録 監査, Clock 時計) {
        this.棚卸の保管庫 = 棚卸の保管庫;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    @Transactional(readOnly = true)
    public 棚卸一覧 一覧() {
        return 棚卸の保管庫.すべての棚卸();
    }

    @Transactional(readOnly = true)
    public 棚卸 照会(String 番号) {
        return 読む(番号);
    }

    @Transactional(readOnly = true)
    public int 引当済数(製品コード 製品) {
        return 棚卸の保管庫.引当済数(製品);
    }

    @Transactional(readOnly = true)
    public int 出荷の指示中の数(製品コード 製品) {
        return 棚卸の保管庫.出荷の指示中の数(製品);
    }

    @Transactional
    public 棚卸 始める() {
        return 棚卸の保管庫.始める(LocalDate.now(時計));
    }

    @Transactional
    public void 入力する(String 番号, int 版, 棚卸明細一覧 入力) {
        棚卸の保管庫.保存する(版を合わせる(読む(番号), 版).入力する(入力));
    }

    /**
     * 入力を保存してから確定し、差異を在庫に反映する。
     * 始めた後に在庫が動いた製品があれば、確定せずに帳簿の数を取り直して、その明細を返す。
     */
    @Transactional
    public 棚卸明細一覧 確定する(String 番号, int 版, 棚卸明細一覧 入力) {
        棚卸 入力後 = 版を合わせる(読む(番号), 版).入力する(入力);
        棚卸明細一覧 動いた = 入力後.明細().動いた明細(棚卸の保管庫::押さえて数える);
        if (!動いた.値().isEmpty()) {
            棚卸の保管庫.保存する(入力後.数え直す(動いた));
            return 動いた;
        }
        棚卸 確定後 = 入力後.確定する();
        棚卸の保管庫.保存する(確定後);
        LocalDateTime 日時 = LocalDateTime.now(時計);
        確定後.明細().差異のある明細().値().forEach(明細 -> 調整する(確定後, 明細, 日時));
        監査.確定した(new 監査の対象("棚卸データ", 番号), "");
        return 動いた;
    }

    private void 調整する(棚卸 棚卸, 棚卸明細 明細, LocalDateTime 日時) {
        棚卸の保管庫.調整を記録する(棚卸, 明細, 棚卸の保管庫.押さえて読む(明細.製品()).割り付ける(明細.差異()), 日時);
    }

    private 棚卸 読む(String 番号) {
        return 棚卸の保管庫.読む(番号).orElseThrow(() -> new 業務ルール違反("棚卸がありません: " + 番号));
    }

    private static 棚卸 版を合わせる(棚卸 棚卸, int 版) {
        if (棚卸.版() != 版) {
            throw new 業務ルール違反("他の人が先に更新しました。開き直してください");
        }
        return 棚卸;
    }
}
