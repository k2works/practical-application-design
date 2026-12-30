package com.example.productionmanagement.export.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出力できるデータ。 */
@ValueObject
public enum 出力の種類 {
    results("工程実績", "発生日,ロット,製品コード,製品名,工程,加工数,手直し,段取時間（分）,担当者"),
    products("製品在庫", "製品コード,製品名,期間末の在庫数"),
    materials("資材の受払", "日付,区分,資材コード,資材名,増減数,単位");

    private final String 表示名;
    private final String 列;

    出力の種類(String 名前, String 見出し) {
        this.表示名 = 名前;
        this.列 = 見出し;
    }

    public String 名前() {
        return 表示名;
    }

    public CSVの行 見出し() {
        return new CSVの行(List.of(列.split(",")));
    }

    /** 画面で選んだ値から決める。 */
    public static 出力の種類 選ぶ(String 値) {
        return Stream.of(values())
                .filter(種類 -> 種類.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("出力するデータを選んでください"));
    }
}
