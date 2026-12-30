package com.example.salesmanagement.ecorder.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** EC 注文の出荷の記録の SQL。 */
@Mapper
public interface EC出荷Mapper {

    void 追記する(@Param("行") EC出荷の追記 行);

    EC出荷の行 探す(@Param("番号") String 番号);

    /** 番号が空でないときだけ呼ぶ（IN の括弧が空になる）。 */
    List<EC注文別の出荷の行> まとめて探す(@Param("番号") List<String> 番号);

    List<EC注文別の出荷の行> 直近の出荷(@Param("件数") int 件数);

    /** パターンは、呼び出し側で {@code % _ \} をエスケープ済み（エスケープ文字は {@code \}）。 */
    List<EC注文別の出荷の行> 検索する(@Param("パターン") String パターン, @Param("件数") int 件数);

    void 訂正を追記する(@Param("行") EC配送番号訂正の追記 行);
}
