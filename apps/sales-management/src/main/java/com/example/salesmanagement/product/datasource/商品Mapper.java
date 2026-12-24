package com.example.salesmanagement.product.datasource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品の SQL。
 */
@Mapper
public interface 商品Mapper {

    void 商品を登録する(
            @Param("行") 商品の行 行,
            @Param("会計区分") String 会計区分,
            @Param("在庫の管理") boolean 在庫の管理,
            @Param("操作者") String 操作者);

    void 単価を登録する(@Param("行") 商品の行 行, @Param("操作者") String 操作者);

    void 商品を更新する(@Param("行") 商品の更新行 行, @Param("操作者") String 操作者);

    void 販売単価を追加する(@Param("商品コード") String 商品コード, @Param("行") 販売条件の行 行, @Param("操作者") String 操作者);

    void 販売単価を閉じる(@Param("商品コード") String 商品コード, @Param("行") 販売条件の行 行, @Param("操作者") String 操作者);

    List<販売条件の行> 販売条件を読む(@Param("商品コード") String 商品コード);

    List<入荷できる商品の行> 入荷できる商品を探す();

    List<入荷できる商品の行> 入荷できる商品をコードで探す(@Param("商品コード") String 商品コード);

    List<商品の行> 名称で探す(@Param("一部") String 一部);

    int 同じ名称の商品を数える(@Param("名称") String 名称);

    List<String> 分類の商品コード(@Param("分類コード") String 分類コード);

    List<商品の行> 商品コードで探す(@Param("商品コード") String 商品コード);

    void 構成の版を登録する(@Param("商品コード") String 商品コード, @Param("版") int 版, @Param("作成日時") LocalDateTime 作成日時,
            @Param("操作者") String 操作者);

    void 構成の明細を登録する(@Param("行") 構成の行 行, @Param("操作者") String 操作者);

    List<商品の行> ギフトセットを探す();

    List<構成の行> 構成を読む(@Param("商品コード") String 商品コード);

    String 商品を押さえる(@Param("商品コード") String 商品コード);

    Integer 構成の版(@Param("商品コード") String 商品コード, @Param("翌日") LocalDateTime 翌日);

    List<String> この商品を詰めるギフトセット(@Param("商品コード") String 商品コード);

    List<商品の行> 構成商品の候補を探す(@Param("指定日") LocalDate 指定日);

    List<商品の行> 販売できる商品を探す(
            @Param("一部") String 名称の一部, @Param("分類コード") String 分類コード, @Param("指定日") LocalDate 指定日);
}
