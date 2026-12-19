package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/**
 * CSV の文字列を、行と欄に分ける。引用符で囲んだ欄は、カンマ・改行・二重の引用符を含められる。
 */
final class CSVの読み取り {

    /** 前の欄の直後から始まる欄 1 つと、その後ろの区切り（カンマ、改行、終わり）。 */
    private static final Pattern 欄の形 = Pattern.compile("\\G(?:\"((?:[^\"]++|\"\")*+)\"|([^\",\n]*+))(,|\n|\\z)");

    /** 欄の数の上限。行と欄のオブジェクトを、ファイルの大きさに比例して作り続けないために打ち切る。 */
    private static final int 最大の欄数 = 100_000;

    private CSVの読み取り() {
    }

    static List<CSVの行> 読む(String 文字列) {
        String 対象 = 文字列.replace("\r\n", "\n").replace('\r', '\n');
        List<CSVの行> 行一覧 = new ArrayList<>();
        List<String> 欄一覧 = new ArrayList<>();
        List<MatchResult> 欄の結果 = 欄を取り出す(対象);
        for (MatchResult 欄 : 欄の結果) {
            if (欄.start() == 対象.length() && 欄一覧.isEmpty()) {
                continue;
            }
            欄一覧.add(値(欄));
            if (!",".equals(欄.group(3))) {
                行一覧.add(new CSVの行(次の行番号(行一覧), 欄一覧));
                欄一覧.clear();
            }
        }
        最後まで読めたことを確かめる(欄の結果, 対象.length(), 次の行番号(行一覧));
        return List.copyOf(行一覧);
    }

    private static List<MatchResult> 欄を取り出す(String 対象) {
        List<MatchResult> 欄の結果 = 欄の形.matcher(対象).results().limit(最大の欄数 + 1L).toList();
        if (欄の結果.size() > 最大の欄数) {
            throw new 業務ルール違反(商品のCSV.件数の超過);
        }
        return 欄の結果;
    }

    private static void 最後まで読めたことを確かめる(List<MatchResult> 欄の結果, int 長さ, int 行番号) {
        int 読めた長さ = 欄の結果.isEmpty() ? 0 : 欄の結果.getLast().end();
        if (読めた長さ < 長さ) {
            throw new 業務ルール違反(行番号 + " 行目: 引用符（\"）の使い方が正しくありません。\" を含む欄は、欄を \" で囲み、中の \" を \"\" と書きます");
        }
    }

    private static String 値(MatchResult 欄) {
        return 欄.group(1) == null ? 欄.group(2) : 欄.group(1).replace("\"\"", "\"");
    }

    private static int 次の行番号(List<CSVの行> 行一覧) {
        return 行一覧.isEmpty() ? 1 : 行一覧.getLast().次の行番号();
    }
}
