package com.example.productionmanagement.shared;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が 1 行で入力する文字列。前後の空白は除く。項目名は、断るときの文に使う。 */
@ValueObject
public record 入力の文字列(String 項目名, String 値) {

    private static final Pattern 年月日 = Pattern.compile("20\\d{2}-\\d{2}-\\d{2}");

    public 入力の文字列 {
        値 = 値.strip();
        if (値.chars().anyMatch(Character::isISOControl)) {
            throw new 業務ルール違反(項目名 + "に、改行などの制御文字は使えません");
        }
    }

    public 入力の文字列 必須() {
        if (値.isEmpty()) {
            throw new 業務ルール違反(項目名 + "を入力してください");
        }
        return this;
    }

    /** 年-月-日の日付として読む。桁の打ち間違いを防ぐため、2000 年から 2099 年までに限る。 */
    public LocalDate 日付() {
        if (!年月日.matcher(値).matches()) {
            throw 読めない日付();
        }
        try {
            return LocalDate.parse(値);
        } catch (DateTimeException 例外) {
            throw (業務ルール違反) 読めない日付().initCause(例外);
        }
    }

    private 業務ルール違反 読めない日付() {
        return new 業務ルール違反(項目名 + "を入力してください");
    }

    public 入力の文字列 以内(int 文字数) {
        if (値.length() > 文字数) {
            throw new 業務ルール違反(項目名 + "は " + 文字数 + " 文字以内で入力してください");
        }
        return this;
    }
}
