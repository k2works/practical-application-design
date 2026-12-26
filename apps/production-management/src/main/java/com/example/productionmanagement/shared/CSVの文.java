package com.example.productionmanagement.shared;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が選んだ CSV の、行の並び。文字コードは UTF-8 か Shift_JIS。値にコンマは含められない。 */
@ValueObject
public record CSVの文(List<String> 行) {

    public CSVの文 {
        行 = List.copyOf(行);
    }

    public static CSVの文 読む(byte[] 内容) {
        return new CSVの文(文字にする(内容).replace("\uFEFF", "").stripTrailing().lines().toList());
    }

    public boolean 見出しが(String 見出し) {
        return !行.isEmpty() && 見出し.equals(行.getFirst().replace("\"", "").strip());
    }

    /** 1 行を、引用符と前後の空白を除いた列に分ける。 */
    public static CSVの列 列(String 一行) {
        return new CSVの列(Stream.of(一行.split(",", -1)).map(値 -> 値.replace("\"", "").strip()).toList());
    }

    private static String 文字にする(byte[] 内容) {
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(内容)).toString();
        } catch (CharacterCodingException _) {
            return new String(内容, Charset.forName("windows-31j"));
        }
    }
}
