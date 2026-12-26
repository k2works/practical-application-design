package com.example.productionmanagement.shipping.datasource;

import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷明細;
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

    void 出荷を登録する(@Param("出荷") 出荷 出荷, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("番号") String 番号, @Param("明細") 出荷明細 明細, @Param("操作者") String 操作者);

    Optional<出荷の行> 指示の出荷(@Param("要求") UUID 要求);

    List<出荷明細の行> 明細(@Param("番号") String 番号);
}
