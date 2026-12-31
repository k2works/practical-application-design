package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.Service;

/**
 * CSV の読み取り。
 * 引用符の中のコンマと改行は、欄の内容にする。空の行は飛ばし、行の番号はファイルの中の番号にする。
 */
@Service
final class CSVの読み取り {

    private static final char 引用符 = '"';
    /** 次のコンマか行の終わりまでが 1 つの欄。引用符で囲んだところのコンマは区切りにしない。 */
    private static final Pattern 欄の形 = Pattern.compile("\\G((?:\"[^\"]*+\"|[^,\"]++)*+)(,|\\z)");

    private CSVの読み取り() {
    }

    static 取込の行一覧 行に分ける(String 文) {
        String[] 物理行 = 文.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        int[] 引用符の数 = 引用符を数える(物理行);
        // 引用符の数が偶数になる行で、1 件が終わる。
        int[] 終わり = IntStream.range(0, 物理行.length).filter(行 -> 引用符の数[行] % 2 == 0).toArray();
        if (引用符の数[物理行.length - 1] % 2 != 0) {
            throw new 業務ルール違反("引用符（\"）が閉じていません。");
        }
        return new 取込の行一覧(IntStream.range(0, 終わり.length)
                .mapToObj(件 -> 行にする(物理行, 件 == 0 ? 0 : 終わり[件 - 1] + 1, 終わり[件]))
                .filter(取込の行::内容がある)
                .toList());
    }

    /** その行までの引用符の数の合計。 */
    private static int[] 引用符を数える(String... 物理行) {
        int[] 数 = Arrays.stream(物理行).mapToInt(行 -> (int) 行.chars().filter(字 -> 字 == 引用符).count()).toArray();
        Arrays.parallelPrefix(数, Integer::sum);
        return 数;
    }

    private static 取込の行 行にする(String[] 物理行, int 始め, int 終わり) {
        String 一件 = Arrays.stream(物理行, 始め, 終わり + 1).collect(Collectors.joining("\r\n"));
        String[] 欄 = 欄の形.matcher(一件).results()
                // 行の終わりに空の一致がもう 1 つ出るので、前がコンマか先頭のものだけを欄にする。
                .filter(一致 -> 一致.start() == 0 || 一件.charAt(一致.start() - 1) == ',')
                .map(一致 -> 中身(一致.group(1)))
                .toArray(String[]::new);
        return new 取込の行(始め + 1, new 取込の欄(Arrays.asList(欄)));
    }

    private static String 中身(String 欄) {
        String 値 = 欄.strip();
        boolean 囲まれている = 値.length() > 1 && 値.charAt(0) == 引用符 && 値.charAt(値.length() - 1) == 引用符;
        return 囲まれている ? 値.substring(1, 値.length() - 1).replace("\"\"", "\"") : 値;
    }
}
