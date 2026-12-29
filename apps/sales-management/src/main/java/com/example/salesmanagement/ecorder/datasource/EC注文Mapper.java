package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** EC 注文の SQL。EC 注文・明細・顧客・状態履歴の表だけを書く。 */
@Mapper
public interface EC注文Mapper {

    /** EC 注文番号への同時の操作を直列にする（取引の間だけの advisory lock）。 */
    List<Integer> 押さえる(@Param("空間") int 空間, @Param("番号") String 番号);

    /** 同じ EC 注文番号が無いときだけ追記する。追記した行数（0 か 1）を返す。 */
    int 注文を追記する(@Param("番号") String 番号, @Param("日時") LocalDateTime 日時, @Param("配送先") String 配送先,
            @Param("操作者") String 操作者);

    void 顧客を追記する(@Param("番号") String 番号, @Param("行") EC注文の行 行, @Param("操作者") String 操作者);

    void 明細を追記する(@Param("番号") String 番号, @Param("行番号") int 行番号, @Param("行") EC明細の行 行,
            @Param("操作者") String 操作者);

    void 状態を追記する(@Param("番号") String 番号, @Param("状態") String 状態, @Param("操作者") String 操作者);

    List<String> 保留の注文番号();

    List<EC要約の行> 要約を探す();

    /** 出荷指示済のあとにキャンセルになった注文を、新しい順に、件数まで。 */
    List<取り消された指示の行> 取り消された指示を探す(@Param("件数") int 件数);

    List<String> 未対応の商品コード();

    List<EC注文の行> 注文を探す(@Param("番号") String 番号);

    List<EC明細の行> 明細を探す(@Param("番号") String 番号);

    /** 番号が空でないときだけ呼ぶ（IN の括弧が空になる）。 */
    List<EC注文の行> 注文をまとめて探す(@Param("番号") List<String> 番号);

    /** 番号が空でないときだけ呼ぶ。注文の順、行番号の順。 */
    List<EC注文別の明細の行> 明細をまとめて探す(@Param("番号") List<String> 番号);
}
