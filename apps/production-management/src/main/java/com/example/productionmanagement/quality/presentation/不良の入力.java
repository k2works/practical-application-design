package com.example.productionmanagement.quality.presentation;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.quality.domain.不良;
import com.example.productionmanagement.quality.domain.不良の内容;
import com.example.productionmanagement.quality.domain.不良の原因;
import com.example.productionmanagement.quality.domain.原因区分;
import com.example.productionmanagement.quality.domain.検査番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.regex.Pattern;

/** 不良を記録する画面の入力。 */
record 不良の入力(String request, String inspection, String process, String cause, String description,
        String quantity) {

    private static final Pattern 数の形 = Pattern.compile("\\d{1,6}");

    不良 記録() {
        if (!数の形.matcher(quantity.strip()).matches()) {
            throw new 業務ルール違反("数量は、1 以上の整数で入力してください");
        }
        return new 不良(確定要求ID.読む(request), new 検査番号(inspection),
                new 不良の原因(new 工程コード(process), 原因区分.選ぶ(cause)),
                new 不良の内容(description, Integer.parseInt(quantity.strip())));
    }
}
