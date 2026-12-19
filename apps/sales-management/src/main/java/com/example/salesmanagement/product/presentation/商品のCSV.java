package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.取込のファイル;
import com.example.salesmanagement.product.application.取込の商品;
import com.example.salesmanagement.product.application.取込の商品一覧;
import com.example.salesmanagement.product.application.行の誤り;
import com.example.salesmanagement.product.application.行の誤り一覧;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.業務ルール違反;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.web.multipart.MultipartFile;

/**
 * 商品を一括登録する CSV ファイル（US-06）。
 */
final class 商品のCSV {

    static final String 見出し = "商品名,読み,商品区分,販売単位,温度帯,価格,税区分,税率区分,円未満の丸め,規格,原価";
    static final String 件数の超過 = "商品は 1,000 行までです。ファイルを分けてください";
    private static final int 列の数 = 11;
    private static final Pattern 数字だけ = Pattern.compile("\\d+");
    private static final int 最大の件数 = 1_000;
    private static final long 最大のバイト数 = 1024L * 1024;

    private 商品のCSV() {
    }

    /** ファイル全体の誤り（形、大きさ、件数）は例外にし、行ごとの誤りは集めて返す。 */
    static 取込のファイル 読む(MultipartFile ファイル) {
        List<CSVの行> 行一覧 = CSVの読み取り.読む(文字列にする(中身(ファイル)));
        if (行一覧.isEmpty() || !見出し.equals(見出しの形(行一覧.getFirst()))) {
            throw new 業務ルール違反("1 行目の見出しが決まった形ではありません。" + 見出し + " にしてください");
        }
        List<CSVの行> 商品の行 = 行一覧.stream().skip(1).filter(行 -> !行.空である()).toList();
        if (商品の行.isEmpty()) {
            throw new 業務ルール違反("商品の行がありません");
        }
        if (商品の行.size() > 最大の件数) {
            throw new 業務ルール違反(件数の超過);
        }
        return 行を読む(商品の行);
    }

    private static 取込のファイル 行を読む(List<CSVの行> 商品の行) {
        List<取込の商品> 商品一覧 = new ArrayList<>();
        List<行の誤り> 読めない行 = new ArrayList<>();
        for (CSVの行 行 : 商品の行) {
            try {
                商品一覧.add(商品にする(行));
            } catch (業務ルール違反 e) {
                読めない行.add(new 行の誤り(行.行番号(), 行.欄().getFirst().strip(), e.getMessage()));
            }
        }
        return new 取込のファイル(new 取込の商品一覧(商品一覧), new 行の誤り一覧(読めない行));
    }

    private static String 見出しの形(CSVの行 行) {
        return String.join(",", 行.欄().stream().map(String::strip).toList());
    }

    private static byte[] 中身(MultipartFile ファイル) {
        if (ファイル == null || ファイル.isEmpty()) {
            throw new 業務ルール違反("ファイルを選んでください");
        }
        if (ファイル.getSize() > 最大のバイト数) {
            throw new 業務ルール違反("ファイルは 1 MB までです");
        }
        try {
            return ファイル.getBytes();
        } catch (IOException e) {
            throw 違反("ファイルを読めませんでした。もう一度選んでください", e);
        }
    }

    /** UTF-8 で解けなければ、Excel の既定の Shift_JIS（windows-31j）として読む。 */
    private static String 文字列にする(byte[] 中身) {
        業務ルール違反 違反 = new 業務ルール違反("文字を読めません。UTF-8 か Shift_JIS で保存してください");
        for (Charset 文字コード : Stream.of(StandardCharsets.UTF_8, Charset.forName("windows-31j")).toList()) {
            try {
                String 文字列 = 文字コード.newDecoder().decode(ByteBuffer.wrap(中身)).toString();
                return 文字列.startsWith("\uFEFF") ? 文字列.substring(1) : 文字列;
            } catch (CharacterCodingException e) {
                違反.addSuppressed(e);
            }
        }
        throw 違反;
    }

    private static 取込の商品 商品にする(CSVの行 行) {
        if (行.欄().size() != 列の数) {
            throw new 業務ルール違反("列の数が " + 列の数 + " ではありません");
        }
        List<String> 欄 = 行.欄().stream().map(String::strip).toList();
        値を確かめる(欄);
        商品の入力 入力 = new 商品の入力(欄.get(2), 欄.get(0), 欄.get(1), 欄.get(3), 欄.get(4),
                欄.get(6), 欄.get(7), 欄.get(8), 欄.get(5), 欄.get(9), 欄.get(10));
        return new 取込の商品(行.行番号(), 入力.内容(), 入力.単価());
    }

    /** 画面の登録は選んで入れる欄を、ファイルでは書くので、書ける値を理由に示す。 */
    private static void 値を確かめる(List<String> 欄) {
        書ける値(欄.get(2), "商品区分", Arrays.stream(商品区分.values()), 商品区分::単品で登録する);
        書ける値(欄.get(3), "販売単位", Arrays.stream(販売単位.values()), 単位 -> 単位 != 販売単位.仕様売り);
        書ける値(欄.get(4), "温度帯", Arrays.stream(温度帯.values()), 温度 -> true);
        書ける値(欄.get(6), "税区分", Arrays.stream(税区分.values()), 区分 -> true);
        書ける値(欄.get(7), "税率区分", Arrays.stream(税率区分.values()), 区分 -> true);
        書ける値(欄.get(8), "円未満の丸め", Arrays.stream(円未満の丸め方.values()), 丸め -> true);
        if (!数字だけ.matcher(欄.get(5)).matches()) {
            throw new 業務ルール違反("価格は数字だけで書いてください（例：1200）");
        }
    }

    /** 名称が合わない値を断る。案内には、ファイルに書いて登録できる値だけを並べる。 */
    private static <E extends Enum<E>> void 書ける値(String 値, String 項目, Stream<E> 候補, Predicate<E> 案内する) {
        List<E> 一覧 = 候補.toList();
        if (一覧.stream().noneMatch(候補値 -> 候補値.name().equals(値))) {
            String 案内 = 一覧.stream().filter(案内する).map(Enum::name).collect(Collectors.joining("・"));
            throw new 業務ルール違反(項目 + "は、" + 案内 + "のどれかにしてください");
        }
    }

    private static 業務ルール違反 違反(String 理由, Exception 原因) {
        業務ルール違反 違反 = new 業務ルール違反(理由);
        違反.initCause(原因);
        return 違反;
    }
}
