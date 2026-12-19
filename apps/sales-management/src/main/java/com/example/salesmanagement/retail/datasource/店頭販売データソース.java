package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.支払手段;
import com.example.salesmanagement.retail.domain.取消の記録;
import com.example.salesmanagement.retail.domain.取消の対象;
import com.example.salesmanagement.retail.domain.店頭販売;
import com.example.salesmanagement.retail.domain.店頭販売の記録先;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.記録した明細;
import com.example.salesmanagement.retail.domain.店頭販売番号;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.retail.domain.販売の記録;
import com.example.salesmanagement.retail.domain.販売の金額;
import com.example.salesmanagement.retail.domain.販売の一覧;
import com.example.salesmanagement.retail.domain.販売の概要;
import com.example.salesmanagement.retail.domain.販売の明細;
import com.example.salesmanagement.retail.domain.販売の明細の一覧;
import com.example.salesmanagement.retail.domain.販売ごとの明細の一覧;
import com.example.salesmanagement.retail.domain.販売ごとの明細の行;
import com.example.salesmanagement.retail.domain.販売回数;
import com.example.salesmanagement.retail.domain.販売明細;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 店頭販売のデータソース。書くのは追記だけ。
 */
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "外側の層が、ドメインの口を実装する。依存が内側へ向く形。")
@GuidedTour(rank = 70,
        description = "販売の見出しと明細を追記する。更新も削除もしない。確定要求 ID の一意制約が、同時の二重登録を止める。")
@Repository
public class 店頭販売データソース implements 店頭販売リポジトリ {

    private final 店頭販売Mapper mapper;
    private final 操作者の提供 操作者;

    public 店頭販売データソース(店頭販売Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 店頭販売の記録先 登録する(店頭販売 店頭販売) {
        String ログインID = 操作者.ログインID();
        mapper.販売を登録する(見出し(店頭販売), ログインID);
        int 行番号 = 0;
        for (販売明細 明細 : 店頭販売.明細()) {
            行番号++;
            mapper.明細を登録する(明細の行(店頭販売.番号().値(), 行番号, 明細), ログインID);
        }
        long 販売ID = mapper.販売のID(店頭販売.番号().値());
        return new 店頭販売の記録先(販売ID, new 記録した明細(mapper.明細のID(販売ID)));
    }

    @Override
    public 販売の一覧 その日の販売(LocalDate 日) {
        return new 販売の一覧(mapper.その日の販売(日, 販売の一覧.最大件数).stream()
                .map(行 -> new 販売の概要(行.番号(), 行.販売日時(), 行.顧客コード(), 行.合計(), 行.取消済み(),
                        行.先頭の商品名(), 行.点数(), 行.後入力()))
                .toList());
    }

    @Override
    public 商品コードの一覧 販売の商品(String 店頭販売番号) {
        return new 商品コードの一覧(mapper.販売の商品(店頭販売番号).stream().map(商品コード::new).toList());
    }

    @Override
    public boolean 顧客の販売である(String 店頭販売番号, 顧客番号 顧客) {
        return mapper.顧客の販売である(店頭販売番号, 顧客.値());
    }

    @Override
    public boolean 控え番号がある(String 控え番号) {
        return mapper.控え番号がある(控え番号, 販売の記録.控えの外部システム);
    }

    @Override
    public boolean 同じ日時と合計の後入力がある(LocalDateTime 販売日時, long 税込の合計) {
        return mapper.同じ日時と合計の後入力がある(販売日時, 税込の合計);
    }

    @Override
    public 販売ごとの明細の一覧 期間の明細(集計期間 期間) {
        return new 販売ごとの明細の一覧(mapper.期間の明細(
                期間.開始(), 期間.終了(), 期間.終了().plusDays(1), 販売ごとの明細の一覧.最大行数 + 1).stream()
                .map(行 -> new 販売ごとの明細の行(行.販売番号(), 行.控え番号(), 行.日時(), 行.取消(), 行.後入力(), 行.行番号(),
                        行.商品コード(), 行.商品名(), 行.数量(), 行.単位(), 行.金額()))
                .toList());
    }

    @Override
    public 販売の明細の一覧 明細(String 販売番号) {
        return new 販売の明細の一覧(mapper.明細(販売番号).stream()
                .map(行 -> new 販売の明細(行.商品名(), 行.数量(), 行.単位(), new 金額(行.金額())))
                .toList());
    }

    @Override
    public Optional<取消の対象> 取消の対象を探す(String 販売番号) {
        return Optional.ofNullable(mapper.取消の対象を探す(販売番号))
                .map(行 -> new 取消の対象(行.販売ID(), 行.販売日(), 行.取消済み()));
    }

    @Override
    public void 取り消す(取消の記録 記録, long 赤伝売上ID) {
        mapper.取消を登録する(
                new 取消の行(記録.販売ID(), 記録.内容().理由().name(), 記録.内容().備考().orElse(null),
                        記録.取消日時(), 記録.取消者コード(), 赤伝売上ID),
                操作者.ログインID());
    }

    @Override
    public 販売回数 販売回数を数える(LocalDateTime 以降) {
        return new 販売回数(mapper.販売回数を数える(以降).stream()
                .collect(Collectors.toMap(行 -> new 商品コード(行.商品コード()), 販売回数の行::件数)));
    }

    @Override
    public Optional<記録した販売> 探す(UUID 確定要求ID) {
        List<記録した販売の行> 行 = mapper.確定要求IDで探す(確定要求ID.toString());
        return 行.stream().findFirst().map(見出し -> new 記録した販売(
                new 店頭販売番号(見出し.番号()),
                new 下書き(
                        行.stream().map(明細 -> new 下書きの行(new 商品コード(明細.商品コード()), 明細.数量())).toList()),
                new 会計の付帯(
                        見出し.顧客コード() == null ? null : new 顧客番号(見出し.顧客コード()),
                        見出し.支払手段() == null ? null : 支払手段.valueOf(見出し.支払手段())),
                new 販売の金額(new 金額(見出し.販売金額()), new 金額(見出し.消費税額()), new 金額(見出し.販売合計()))));
    }

    private static 店頭販売の行 見出し(店頭販売 販売) {
        販売の金額 金額 = 販売.明細().金額();
        return new 店頭販売の行(
                販売.番号().値(),
                販売.記録().販売日時(),
                販売.記録().担当者コード(),
                金額.本体().円(),
                金額.消費税().円(),
                金額.税込().円(),
                販売.記録().確定要求ID().toString(),
                販売.付帯().顧客().map(顧客番号::値).orElse(null),
                販売.付帯().顧客().map(顧客番号::枝番).orElse(null),
                販売.付帯().支払().map(Enum::name).orElse(null),
                販売.記録().後入力(),
                販売.記録().控え番号() == null ? null : 販売の記録.控えの外部システム,
                販売.記録().控え番号());
    }

    private static 店頭販売明細の行 明細の行(String 番号, int 行番号, 販売明細 明細) {
        return new 店頭販売明細の行(
                番号,
                行番号,
                明細.品().商品コード().値(),
                明細.品().名称(),
                明細.品().構成版(),
                明細.品().販売単位().name(),
                明細.個数(),
                明細.品().販売単位().単位(),
                明細.値付け().単価().金額().円(),
                明細.金額().円(),
                明細.値付け().税区分().name(),
                明細.値付け().税率(),
                明細.消費税額().円());
    }
}
