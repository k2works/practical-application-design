package com.example.accounting.security.datasource;

import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.記録の内容;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 変更ログに足す行。
 * 番号は DB が付けるため、足した後に MyBatis が入れる。
 */
class 変更ログの行 {

    private Integer id;
    private final 監査の対象 対象;
    private final 変更の前後 変更;
    private final LocalDateTime 日時;
    private final String 操作者;

    変更ログの行(監査の対象 対象, 変更の前後 変更, LocalDateTime 日時, String 操作者) {
        this.対象 = 対象;
        this.変更 = 変更;
        this.日時 = 日時;
        this.操作者 = 操作者;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTable() {
        return 対象.種類();
    }

    public String getKey() {
        return 対象.キー();
    }

    public String getType() {
        if (変更.後().isEmpty()) {
            return "DELETE";
        }
        return 変更.前().isPresent() ? "UPDATE" : "INSERT";
    }

    /** 新しく作ったときは null。 */
    public Map<String, String> getBefore() {
        return 変更.前().map(記録の内容::項目).orElse(null);
    }

    /** 削除したときは null。 */
    public Map<String, String> getAfter() {
        return 変更.後().map(記録の内容::項目).orElse(null);
    }

    public LocalDateTime getAt() {
        return 日時;
    }

    public String getOperator() {
        return 操作者;
    }
}
