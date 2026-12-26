package com.example.productionmanagement.planning.datasource;

import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.工程の予定;
import com.example.productionmanagement.planning.domain.生産ロット;
import java.util.List;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 生産ロットのマッパー。 */
@Mapper
public interface 生産ロットMapper {

    void ロットを登録する(@Param("ロット") 生産ロット ロット, @Param("要求") UUID 要求,
            @Param("操作者") String 操作者);

    void 工程を登録する(@Param("番号") ロット番号 番号, @Param("工程") ロット工程 工程, @Param("操作者") String 操作者);

    void 対応を登録する(@Param("番号") ロット番号 番号, @Param("対応") 対応受注明細 対応, @Param("操作者") String 操作者);

    List<対応数量の行> 未完成ロットの対応数量();

    int 未完成ロットの見込の数(@Param("製品") String 製品);

    List<出荷期限の行> 未完成ロットの出荷期限();

    List<ロットの行> 未完成のロット();

    List<対応の行> 未完成ロットの対応();

    List<対応の行> 対応(@Param("番号") List<String> 番号);

    List<ロットの行> 週のロット(@Param("週") 対象週 週);

    List<ロットの行> 予定のないロット();

    List<ロットの行> 仕上完了のロット();

    List<ロットの行> 手直し中のロット();

    List<ロットの行> 処置待ちのロット();

    List<ロットの行> 番号のロット(@Param("番号") List<String> 番号);

    List<String> 週のロットを押さえる(@Param("週") 対象週 週);

    List<String> ロットを押さえる(@Param("番号") String 番号);

    int 最後の段取順(@Param("番号") String 番号, @Param("予定") 工程の予定 予定);

    void 工程の予定を保存する(@Param("番号") ロット番号 番号, @Param("工程") ロット工程 工程, @Param("操作者") String 操作者);

    void 段取順を空ける(@Param("番号") ロット番号 番号, @Param("工順") int 工順);

    void 段取順を付ける(@Param("番号") ロット番号 番号, @Param("工順") int 工順, @Param("段取順") int 段取順,
            @Param("操作者") String 操作者);

    void バージョンを進める(@Param("番号") ロット番号 番号, @Param("操作者") String 操作者);

    void 数量を更新する(@Param("ロット") 生産ロット ロット, @Param("操作者") String 操作者);

    void 対応を消す(@Param("番号") ロット番号 番号);

    void 続行を保存する(
            @Param("番号") ロット番号 番号, @Param("工程") ロット工程 工程, @Param("操作者") String 操作者);

    void 持越元を記録する(@Param("番号") ロット番号 番号, @Param("元") ロット番号 元);

    void 状態を保存する(@Param("ロット") 生産ロット ロット, @Param("操作者") String 操作者);
}
