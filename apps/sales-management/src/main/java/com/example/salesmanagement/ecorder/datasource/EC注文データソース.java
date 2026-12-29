package com.example.salesmanagement.ecorder.datasource;

import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC商品コードの一覧;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の要約;
import com.example.salesmanagement.ecorder.domain.EC注文の要約の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の一覧;
import com.example.salesmanagement.ecorder.domain.取り消された出荷指示の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.保留の注文の番号;
import com.example.salesmanagement.ecorder.domain.取り消された出荷指示;
import com.example.salesmanagement.shared.排他の空間;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.金額;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.stereotype.Repository;

/** EC 注文のデータソース。追記だけを行い、状態は履歴の最後の行から導く。 */
@Repository
public class EC注文データソース implements EC注文リポジトリ {

    private final EC注文Mapper mapper;
    private final 操作者の提供 操作者;

    public EC注文データソース(EC注文Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 取り消された出荷指示の一覧 取り消された出荷指示(int 件数) {
        return new 取り消された出荷指示の一覧(mapper.取り消された指示を探す(件数).stream()
                .map(行 -> new 取り消された出荷指示(new EC注文番号(行.番号()), 行.取り消した日時()))
                .toList());
    }

    @Override
    public void 配送依頼の出力を押さえる() {
        mapper.押さえる(排他の空間.EC注文.値(), "EC配送依頼の出力");
    }

    @Override
    public void 対応表との整合を押さえる() {
        mapper.押さえる(排他の空間.EC注文.値(), "EC商品対応表");
    }

    @Override
    public void 押さえる(EC注文番号 番号) {
        mapper.押さえる(排他の空間.EC注文.値(), 番号.値());
    }

    @Override
    public boolean 取り込む(EC注文 注文) {
        String 番号 = 注文.番号().値();
        EC注文の内容 内容 = 注文.内容();
        if (mapper.注文を追記する(番号, 内容.注文日時(), 内容.配送先(), 操作者.ログインID()) == 0) {
            return false;
        }
        EC顧客 顧客 = 内容.顧客();
        mapper.顧客を追記する(番号, new EC注文の行(番号, 内容.注文日時(), 内容.配送先(), 顧客.氏名(), 顧客.メール(),
                顧客.電話番号().map(電話番号::値).orElse(null), 顧客.案内の同意(), 注文.状態().name()), 操作者.ログインID());
        List<EC注文明細> 明細 = 内容.明細().明細().toList();
        IntStream.range(0, 明細.size()).forEach(i -> mapper.明細を追記する(番号, i + 1,
                new EC明細の行(明細.get(i).商品().値(), 明細.get(i).数量(), 明細.get(i).金額().円()), 操作者.ログインID()));
        mapper.状態を追記する(番号, 注文.状態().name(), 操作者.ログインID());
        return true;
    }

    @Override
    public Optional<EC注文> 探す(EC注文番号 番号) {
        return mapper.注文を探す(番号.値()).stream().findFirst().map(行 -> 注文にする(番号, 行));
    }

    @Override
    public EC注文の一覧 まとめて探す(List<EC注文番号> 番号) {
        if (番号.isEmpty()) {
            return new EC注文の一覧(List.of());
        }
        List<String> 値 = 番号.stream().map(EC注文番号::値).toList();
        Map<String, List<EC注文明細>> 明細 = new HashMap<>();
        mapper.明細をまとめて探す(値).forEach(行 -> 明細.computeIfAbsent(行.番号(), k -> new ArrayList<>())
                .add(new EC注文明細(new EC商品コード(行.EC商品コード()), 行.数量(), new 金額(行.金額()))));
        return new EC注文の一覧(mapper.注文をまとめて探す(値).stream()
                .map(行 -> new EC注文(new EC注文番号(行.番号()),
                        EC注文の内容.作る(行.日時(), 行.配送先(), EC顧客.作る(行.氏名(), 行.メール(), 行.電話(), 行.案内の同意()),
                                明細.getOrDefault(行.番号(), List.of())),
                        EC注文の状態.valueOf(行.状態())))
                .toList());
    }

    @Override
    public EC注文の要約の一覧 要約の一覧() {
        return new EC注文の要約の一覧(mapper.要約を探す().stream()
                .map(行 -> new EC注文の要約(new EC注文番号(行.番号()), 行.日時(), EC注文の状態.valueOf(行.状態()), 行.明細数(), 行.結んだ()))
                .toList());
    }

    @Override
    public EC商品コードの一覧 未対応の商品() {
        return new EC商品コードの一覧(mapper.未対応の商品コード().stream().map(EC商品コード::new).toList());
    }

    @Override
    public 保留の注文の番号 保留の注文の番号() {
        return new 保留の注文の番号(mapper.保留の注文番号().stream().map(EC注文番号::new).toList());
    }

    @Override
    public void 状態を記録する(EC注文番号 番号, EC注文の状態 状態) {
        mapper.状態を追記する(番号.値(), 状態.name(), 操作者.ログインID());
    }

    private EC注文 注文にする(EC注文番号 番号, EC注文の行 行) {
        List<EC注文明細> 明細 = mapper.明細を探す(番号.値()).stream()
                .map(明細の行 -> new EC注文明細(new EC商品コード(明細の行.EC商品コード()), 明細の行.数量(), new 金額(明細の行.金額())))
                .toList();
        EC顧客 顧客 = EC顧客.作る(行.氏名(), 行.メール(), 行.電話(), 行.案内の同意());
        return new EC注文(番号, EC注文の内容.作る(行.日時(), 行.配送先(), 顧客, 明細), EC注文の状態.valueOf(行.状態()));
    }
}
