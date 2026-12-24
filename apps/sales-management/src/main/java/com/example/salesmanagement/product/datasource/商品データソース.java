package com.example.salesmanagement.product.datasource;

import com.example.salesmanagement.product.domain.ギフトセット構成;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.構成の履歴;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.product.domain.入荷できる商品の一覧;
import com.example.salesmanagement.product.domain.商品の一覧;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.product.domain.販売条件の履歴;
import com.example.salesmanagement.product.domain.適用期間;
import com.example.salesmanagement.product.domain.販路別販売条件;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.変更の種類;
import com.example.salesmanagement.shared.変更履歴の記録;
import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

/**
 * 商品のデータソース。
 */
@Repository
public class 商品データソース implements 商品リポジトリ {

    private final 商品Mapper mapper;
    private final 操作者の提供 操作者;

    private final 採番 発番;
    private final Clock 時計;
    private final 変更履歴の記録 変更履歴;

    // 保管庫が頼る窓口（採番、時計、操作者、変更履歴）を、すべて受け取る。
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public 商品データソース(商品Mapper mapper, 操作者の提供 操作者, 採番 発番, Clock 時計, 変更履歴の記録 変更履歴) {
        this.mapper = mapper;
        this.操作者 = 操作者;
        this.発番 = 発番;
        this.時計 = 時計;
        this.変更履歴 = 変更履歴;
    }

    @Override
    public 商品コード 商品コードを採番する() {
        return new 商品コード(発番.発番する("PRODUCT", LocalDate.now(時計)));
    }

    @Override
    public void 登録する(商品 商品) {
        for (販路別販売条件 条件 : 商品.販売条件().条件()) {
            商品の行 行 = 行にする(商品, 条件);
            商品区分 区分 = 商品.内容().扱い().区分();
            mapper.商品を登録する(行, 区分.会計区分(), 区分.在庫を管理する(), 操作者.ログインID());
            mapper.単価を登録する(行, 操作者.ログインID());
        }
    }

    @Override
    public Optional<商品> 商品コードで探す(商品コード 商品コード) {
        List<販路別販売条件> 条件 = mapper.販売条件を読む(商品コード.値()).stream().map(商品データソース::条件にする).toList();
        return mapper.商品コードで探す(商品コード.値()).stream()
                .findFirst()
                .map(行 -> 商品にする(行, new 販売条件の履歴(条件)));
    }

    @Override
    public void 構成を登録する(商品コード ギフト商品コード, ギフトセット構成 構成) {
        String 登録者 = 操作者.ログインID();
        try {
            mapper.構成の版を登録する(ギフト商品コード.値(), 構成.版(), LocalDateTime.now(時計), 登録者);
        } catch (DuplicateKeyException 重複) {
            業務ルール違反 違反 = new 業務ルール違反(構成の履歴.競合の理由);
            違反.initCause(重複);
            throw 違反;
        }
        for (構成明細 明細 : 構成.内訳().明細()) {
            mapper.構成の明細を登録する(
                    new 構成の行(ギフト商品コード.値(), 構成.版(), 明細.構成商品コード().値(), 明細.数量()), 登録者);
        }
    }

    @Override
    public 商品の一覧 ギフトセットを探す() {
        return new 商品の一覧(mapper.ギフトセットを探す().stream().map(商品データソース::検索の商品にする).toList());
    }

    @Override
    public 構成の履歴 構成の履歴を探す(商品コード ギフト商品コード) {
        Map<Integer, List<構成の行>> 版ごと = mapper.構成を読む(ギフト商品コード.値()).stream()
                .collect(Collectors.groupingBy(構成の行::構成版));
        return new 構成の履歴(版ごと.entrySet().stream()
                .map(版 -> 構成にする(版.getKey(), 版.getValue()))
                .toList());
    }

    @Override
    public boolean 同じ名称の商品がある(String 名称) {
        return mapper.同じ名称の商品を数える(名称) > 0;
    }

    @Override
    public void 押さえる(商品コード 商品コード) {
        mapper.商品を押さえる(商品コード.値());
    }

    @Override
    public Optional<Integer> 構成の版を探す(商品コード ギフト商品コード, LocalDate 指定日) {
        return Optional.ofNullable(mapper.構成の版(ギフト商品コード.値(), 指定日.plusDays(1).atStartOfDay()));
    }

    @Override
    public 商品コードの一覧 この商品を詰めるギフトセットを探す(商品コード 構成商品コード) {
        return new 商品コードの一覧(mapper.この商品を詰めるギフトセット(構成商品コード.値()).stream().map(商品コード::new).toList());
    }

    private static ギフトセット構成 構成にする(int 版, List<構成の行> 行) {
        return new ギフトセット構成(版, new 構成明細の一覧(行.stream()
                .map(明細 -> new 構成明細(new 商品コード(明細.構成商品コード()), 明細.数量()))
                .toList()));
    }

    @Override
    public 商品の一覧 構成商品の候補を探す(LocalDate 指定日) {
        return new 商品の一覧(mapper.構成商品の候補を探す(指定日).stream().map(商品データソース::検索の商品にする).toList());
    }

    @Override
    public 商品コードの一覧 分類の商品コードを探す(String 分類コード) {
        return new 商品コードの一覧(mapper.分類の商品コード(分類コード).stream().map(商品コード::new).toList());
    }

    @Override
    public 商品の一覧 店頭で販売できる商品を探す(String 名称の一部, LocalDate 指定日) {
        return 販売できる商品(名称の一部, null, 指定日);
    }

    @Override
    public 商品の一覧 店頭で販売できる商品を探す(String 名称の一部, 商品区分 区分, LocalDate 指定日) {
        return 販売できる商品(名称の一部, 区分.分類コード(), 指定日);
    }

    private 商品の一覧 販売できる商品(String 名称の一部, String 分類コード, LocalDate 指定日) {
        String 条件 = 名称の一部.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        List<商品> 商品 = mapper.販売できる商品を探す(条件, 分類コード, 指定日).stream()
                .map(商品データソース::検索の商品にする)
                .toList();
        return new 商品の一覧(商品);
    }

    @Override
    public 入荷できる商品の一覧 入荷できる商品の一覧() {
        return new 入荷できる商品の一覧(mapper.入荷できる商品を探す().stream()
                .map(商品データソース::入荷できる商品にする)
                .toList());
    }

    @Override
    public Optional<入荷できる商品> 入荷できる商品を探す(商品コード 商品コード) {
        return mapper.入荷できる商品をコードで探す(商品コード.値()).stream()
                .map(商品データソース::入荷できる商品にする)
                .findFirst();
    }

    private static 入荷できる商品 入荷できる商品にする(入荷できる商品の行 行) {
        return new 入荷できる商品(new 商品コード(行.商品コード()), 行.商品名(), 温度帯.valueOf(行.温度帯()));
    }

    @Override
    public 商品の一覧 名称で探す(String 名称の一部) {
        String 条件 = 名称の一部.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return new 商品の一覧(mapper.名称で探す(条件).stream().map(商品データソース::検索の商品にする).toList());
    }

    @Override
    public void 更新する(商品 変更前, 商品 変更後) {
        mapper.商品を更新する(更新行(変更後), 操作者.ログインID());
        変更履歴.記録する(new 記録の対象("商品マスタ", 変更後.商品コード().値()), 変更の種類.UPDATE,
                json(更新行(変更前)), json(更新行(変更後)));
    }

    private static 商品の更新行 更新行(商品 商品) {
        商品の内容 内容 = 商品.内容();
        return new 商品の更新行(
                商品.商品コード().値(), 内容.名称().名称(), 内容.名称().読み(), 内容.扱い().温度帯().name(),
                内容.規格と原価().規格(), Optional.ofNullable(内容.規格と原価().原価()).map(金額::円).orElse(null),
                商品.販売終了日());
    }

    private static String json(商品の更新行 行) {
        Map<String, Object> 値 = new LinkedHashMap<>();
        値.put("商品名", 行.商品名());
        値.put("商品名カナ", 行.商品名カナ());
        値.put("温度帯", 行.温度帯());
        値.put("規格", 行.規格());
        値.put("標準原価", 行.標準原価());
        値.put("販売終了日", 行.販売終了日() == null ? null : 行.販売終了日().toString());
        return JsonMapper.shared().writeValueAsString(値);
    }

    @Override
    public void 販売条件を保存する(商品コード 商品コード, 販売条件の履歴 変更前, 販売条件の履歴 変更後) {
        String 変更者 = 操作者.ログインID();
        for (販路別販売条件 条件 : 変更後.条件()) {
            Optional<販路別販売条件> 前 = 同じ開始日の条件(変更前, 条件);
            if (前.isEmpty()) {
                加える(商品コード, 条件, 変更者);
                continue;
            }
            if (!前.get().equals(条件)) {
                閉じる(商品コード, 前.get(), 条件, 変更者);
            }
        }
    }

    private static Optional<販路別販売条件> 同じ開始日の条件(販売条件の履歴 履歴, 販路別販売条件 条件) {
        return 履歴.条件().stream()
                .filter(既存 -> 既存.販路() == 条件.販路() && 既存.適用開始日().equals(条件.適用開始日()))
                .findFirst();
    }

    private void 加える(商品コード 商品コード, 販路別販売条件 条件, String 変更者) {
        販売条件の行 行 = 条件の行(条件);
        mapper.販売単価を追加する(商品コード.値(), 行, 変更者);
        履歴に残す(商品コード, 変更の種類.INSERT, null, 行);
    }

    private void 閉じる(商品コード 商品コード, 販路別販売条件 前, 販路別販売条件 後, String 変更者) {
        販売条件の行 行 = 条件の行(後);
        mapper.販売単価を閉じる(商品コード.値(), 行, 変更者);
        履歴に残す(商品コード, 変更の種類.UPDATE, 条件の行(前), 行);
    }

    private void 履歴に残す(商品コード 商品コード, 変更の種類 種類, 販売条件の行 前, 販売条件の行 後) {
        変更履歴.記録する(
                new 記録の対象("販路別販売単価", 商品コード.値() + "/" + 後.販路() + "/" + 後.適用開始日()),
                種類, 前 == null ? null : json(前), json(後));
    }

    private static 販売条件の行 条件の行(販路別販売条件 条件) {
        return new 販売条件の行(条件.販路().name(), 条件.適用開始日(), 条件.期間().終了日(), 条件.単価().金額().円());
    }

    private static 販路別販売条件 条件にする(販売条件の行 行) {
        return new 販路別販売条件(販路.valueOf(行.販路()), new 単価(new 金額(行.販売単価())),
                new 適用期間(行.適用開始日(), 行.適用終了日()));
    }

    private static String json(販売条件の行 行) {
        Map<String, Object> 値 = new LinkedHashMap<>();
        値.put("販路", 行.販路());
        値.put("適用開始日", 行.適用開始日().toString());
        値.put("適用終了日", 行.適用終了日() == null ? null : 行.適用終了日().toString());
        値.put("販売単価", 行.販売単価());
        return JsonMapper.shared().writeValueAsString(値);
    }

    private static 商品の行 行にする(商品 商品, 販路別販売条件 条件) {
        商品の内容 内容 = 商品.内容();
        return new 商品の行(
                商品.商品コード().値(),
                内容.名称().名称(),
                内容.名称().読み(),
                内容.扱い().区分().分類コード(),
                内容.扱い().販売単位().name(),
                内容.扱い().温度帯().name(),
                内容.税().税区分().name(),
                内容.税().税率区分().name(),
                内容.税().丸め方().name(),
                条件.単価().金額().円(),
                条件.適用開始日(),
                条件.期間().終了日(),
                内容.規格と原価().規格(),
                Optional.ofNullable(内容.規格と原価().原価()).map(金額::円).orElse(null),
                商品.販売終了日());
    }

    private static 商品 検索の商品にする(商品の行 行) {
        販路別販売条件 条件 = new 販路別販売条件(
                販路.直営小売, new 単価(new 金額(行.販売単価())), new 適用期間(行.適用開始日(), 行.適用終了日()));
        return 商品にする(行, new 販売条件の履歴(条件));
    }

    private static 商品 商品にする(商品の行 行, 販売条件の履歴 販売条件) {
        商品区分 区分 = Arrays.stream(商品区分.values())
                .filter(候補 -> 候補.分類コード().equals(行.商品分類コード()))
                .findFirst()
                .orElseThrow();
        商品の内容 内容 = new 商品の内容(
                new 商品名(行.商品名(), 行.商品名カナ()),
                new 取扱区分(区分, 販売単位.valueOf(行.販売単位()), 温度帯.valueOf(行.温度帯())),
                new 税の扱い(税区分.valueOf(行.税区分()), 税率区分.valueOf(行.税率区分()), 円未満の丸め方.valueOf(行.円未満丸め())),
                new 規格と原価(行.規格(), Optional.ofNullable(行.標準原価()).map(金額::new).orElse(null)));
        return new 商品(new 商品コード(行.商品コード()), 内容, 販売条件, 行.販売終了日());
    }
}
