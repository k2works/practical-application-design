package com.example.productionmanagement.shipping.datasource;

import com.example.productionmanagement.shipping.domain.出荷明細の実績一覧;
import com.example.productionmanagement.shipping.domain.納品数量一覧;
import com.example.productionmanagement.shipping.domain.納品数量;
import java.util.Objects;
import com.example.productionmanagement.shipping.domain.出荷する受注明細;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
import java.util.List;
import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.引当の残り;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷の状況;
import com.example.productionmanagement.shipping.domain.出荷の状況一覧;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷待ち;
import com.example.productionmanagement.shipping.domain.出荷待ち一覧;
import com.example.productionmanagement.shipping.domain.出荷明細;
import com.example.productionmanagement.shipping.domain.出荷明細一覧;
import com.example.productionmanagement.shipping.domain.出荷状態;
import com.example.productionmanagement.shipping.domain.出荷番号;
import com.example.productionmanagement.shipping.domain.届け先;
import com.example.productionmanagement.shipping.domain.納品;
import com.example.productionmanagement.shipping.domain.納品リードタイム;
import com.example.productionmanagement.shipping.domain.納品実績;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/** 出荷のデータソース。 */
@Repository
public class 出荷データソース implements 出荷リポジトリ {

    private static final String 出荷の採番コード = "SHIPMENT";

    private final 出荷Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 出荷データソース(出荷Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 出荷番号 出荷番号を採番する(LocalDate 指示日) {
        return new 出荷番号(発番.発番する(出荷の採番コード, 指示日));
    }

    @Override
    public 出荷待ち一覧 出荷待ちの一覧() {
        return new 出荷待ち一覧(mapper.出荷待ちの一覧().stream().map(出荷データソース::出荷待ちにする).toList());
    }

    @Override
    public Optional<出荷待ち> 出荷待ちを読む(受注明細番号 番号) {
        return mapper.出荷待ちを読む(番号).map(出荷データソース::出荷待ちにする);
    }

    /** 同じ要求が別の受注明細に同時に届くと、受注明細を押さえても重なるので、表の制約で見つける。 */
    @Override
    public void 登録する(出荷 出荷) {
        String 登録者 = 操作者.ログインID();
        try {
            mapper.出荷を登録する(出荷, 出荷.受注明細().値().get(0), 登録者);
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) 登録済み.違う内容().initCause(例外);
        }
        出荷.明細().値().forEach(明細 -> mapper.明細を登録する(出荷.番号().値(), 明細, 登録者));
    }

    @Override
    public Optional<出荷> 指示の出荷(確定要求ID 要求) {
        return mapper.指示の出荷(要求.値()).map(this::出荷にする);
    }

    @Override
    public Optional<出荷> 読む(出荷番号 番号) {
        return mapper.番号の出荷(番号.値()).map(this::出荷にする);
    }

    /** 押さえた後に読むので、待っている間に他の人が登録した内容も入る。 */
    @Override
    public Optional<出荷> 押さえて読む(出荷番号 番号) {
        return mapper.押さえる(番号.値()).stream().findFirst().flatMap(押さえた行 -> 読む(番号));
    }

    @Override
    public void 納品を記録する(納品 納品, 出荷明細の実績一覧 明細) {
        String 登録者 = 操作者.ログインID();
        try {
            mapper.出荷を納品済にする(納品, 登録者);
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) 登録済み.違う内容().initCause(例外);
        }
        明細.値().forEach(一つ -> mapper.明細の実績を記録する(
                納品.出荷().値(), 一つ.明細().行番号(), 一つ.数(), 登録者));
    }

    @Override
    public Optional<納品> 要求の納品(確定要求ID 要求) {
        return mapper.要求の納品(要求.値()).map(行 -> new 納品(new 出荷番号(行.出荷番号()),
                new 納品実績(行.出荷日(), 行.納品日(), 要求, 納品した数(mapper.状況(行.出荷番号())))));
    }

    @Override
    public void 遅れの理由を記録する(出荷番号 番号, String 理由) {
        mapper.遅れの理由を記録する(番号.値(), 理由, 操作者.ログインID());
    }

    private static 納品数量一覧 納品した数(List<出荷の状況の行> 行) {
        return new 納品数量一覧(行.stream()
                .filter(一行 -> 一行.実績数量() != null)
                .map(一行 -> new 納品数量(new 受注明細番号(new 受注番号(一行.受注番号()), 一行.受注行番号()), 一行.実績数量()))
                .toList());
    }

    @Override
    public 出荷の状況一覧 納品待ちの一覧() {
        return new 出荷の状況一覧(まとめる(mapper.納品待ちの一覧()));
    }

    @Override
    public Optional<出荷の状況> 状況(出荷番号 番号) {
        return まとめる(mapper.状況(番号.値())).stream().findFirst();
    }

    /** 行は受注明細ごとなので、出荷番号でまとめる。順は保つ。 */
    private static List<出荷の状況> まとめる(List<出荷の状況の行> 行) {
        return 行.stream()
                .collect(Collectors.groupingBy(出荷の状況の行::出荷番号, LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(出荷データソース::状況にする)
                .toList();
    }

    private static 出荷の状況 状況にする(List<出荷の状況の行> 行) {
        出荷の状況の行 先頭 = 行.get(0);
        出荷待ち一覧 対象 = new 出荷待ち一覧(行.stream().map(一行 -> 出荷待ちにする(一行.対象())).toList());
        return new 出荷の状況(new 出荷番号(先頭.出荷番号()), 対象, 先頭.出荷予定日(), 先頭.出荷日(), 先頭.納品日(),
                出荷状態.valueOf(先頭.ステータス()), 納品した数(行), Objects.toString(先頭.遅延理由(), ""));
    }

    private 出荷 出荷にする(出荷の行 行) {
        return new 出荷(new 出荷番号(行.出荷番号()), 受注明細を読む(行.出荷番号()),
                行.出荷予定日(), new 確定要求ID(UUID.fromString(行.指示要求ID())),
                new 出荷明細一覧(mapper.明細(行.出荷番号()).stream().map(出荷データソース::明細にする).toList()),
                出荷状態.valueOf(行.ステータス()));
    }

    private 出荷する受注明細 受注明細を読む(String 出荷番号) {
        return new 出荷する受注明細(mapper.受注明細(出荷番号).stream()
                .map(行 -> new 受注明細番号(new 受注番号(行.受注番号()), 行.受注行番号()))
                .toList());
    }

    private static 出荷明細 明細にする(出荷明細の行 行) {
        在庫の鍵 鍵 = new 在庫の鍵(new 製品コード(行.品目コード()), new 在庫のロット(行.作業指示番号()));
        return new 出荷明細(行.出荷行番号(), new 受注明細番号(new 受注番号(行.受注番号()), 行.受注行番号()),
                new 引当の残り(UUID.fromString(行.引当要求ID()), 鍵, 行.指示数量()));
    }

    private static 出荷待ち 出荷待ちにする(出荷待ちの行 行) {
        return new 出荷待ち(new 受注明細番号(new 受注番号(行.受注番号()), 行.受注行番号()), new 製品コード(行.品目コード()),
                行.受注数量(), 行.納期(),
                new 届け先(行.取引先コード(), 行.納品先番号(), 行.取引先名(), 行.納品先名(), 納品リードタイム.読む(行.納品リードタイム日数())));
    }

    @Override
    public void 取消を記録する(出荷番号 番号) {
        mapper.出荷を取り消す(番号.値(), 操作者.ログインID());
    }

    @Override
    public 出荷待ち一覧 未引当の明細(LocalDate 納期の上限) {
        return new 出荷待ち一覧(mapper.未引当の明細(納期の上限).stream().map(出荷データソース::出荷待ちにする).toList());
    }
}
