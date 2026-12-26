package com.example.productionmanagement.shipping.datasource;

import java.time.LocalDate;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷明細;
import com.example.productionmanagement.shipping.domain.納品;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 出荷のマッパー。 */
@Mapper
public interface 出荷Mapper {

    List<出荷待ちの行> 出荷待ちの一覧();

    Optional<出荷待ちの行> 出荷待ちを読む(@Param("番号") 受注明細番号 番号);

    void 出荷を登録する(@Param("出荷") 出荷 出荷, @Param("先頭") 受注明細番号 先頭, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("番号") String 番号, @Param("明細") 出荷明細 明細, @Param("操作者") String 操作者);

    Optional<出荷の行> 指示の出荷(@Param("要求") UUID 要求);

    Optional<出荷の行> 番号の出荷(@Param("番号") String 番号);

    /** 見つからなければ、何も押さえずに空を返す。 */
    List<Integer> 押さえる(@Param("番号") String 番号);

    void 出荷を納品済にする(@Param("納品") 納品 納品, @Param("操作者") String 操作者);

    void 明細の実績を記録する(@Param("番号") String 番号, @Param("行番号") int 行番号, @Param("数") int 数,
            @Param("操作者") String 操作者);

    void 遅れの理由を記録する(@Param("番号") String 番号, @Param("理由") String 理由, @Param("操作者") String 操作者);

    Optional<納品の行> 要求の納品(@Param("要求") UUID 要求);

    List<出荷の状況の行> 納品待ちの一覧();

    List<出荷の状況の行> 状況(@Param("番号") String 番号);

    List<出荷明細の行> 明細(@Param("番号") String 番号);

    List<出荷待ちの行> 未引当の明細(@Param("上限") LocalDate 上限);

    List<受注明細の行> 受注明細(@Param("番号") String 番号);

    void 出荷を取り消す(@Param("番号") String 番号, @Param("操作者") String 操作者);
}
