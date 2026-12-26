package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 設備コード。現場で付けている番号を、登録のときに入力する。 */
@ValueObject
public record 設備コード(String 値) {

    private static final Pattern 使える文字 = Pattern.compile("[A-Za-z0-9-]{1,20}");

    public static 設備コード 新しく付ける(String 入力) {
        String コード = new 入力の文字列("設備コード", 入力).必須().値();
        if (!使える文字.matcher(コード).matches()) {
            throw new 業務ルール違反("設備コードは、半角の英数字とハイフンで、20 文字以内で入力してください");
        }
        return new 設備コード(コード);
    }
}
