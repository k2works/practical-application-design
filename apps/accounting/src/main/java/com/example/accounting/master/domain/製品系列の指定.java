package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製品系列の指定。
 * 今ある系列を選ぶか、名称を入れて追加するか。
 */
@ValueObject
public record 製品系列の指定(Optional<製品系列コード> 選んだ系列, Optional<マスタ名> 追加する名称) {

    public 製品系列の指定 {
        if (選んだ系列.isPresent() == 追加する名称.isPresent()) {
            throw new 業務ルール違反("製品系列は、一覧から選ぶか、新しい系列名を入れるかの、どちらか一方にしてください。");
        }
    }
}
