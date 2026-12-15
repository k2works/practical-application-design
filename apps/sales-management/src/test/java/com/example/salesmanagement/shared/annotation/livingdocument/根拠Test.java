package com.example.salesmanagement.shared.annotation.livingdocument;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** パッケージが指す ADR は、実在する。 */
class 根拠Test {

    private final List<JavaClass> 根拠のあるパッケージ = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.example.salesmanagement")
            .stream()
            .filter(型 -> 型.isAnnotatedWith(根拠.class))
            .toList();

    @Test
    void 全体の構成はADR005を根拠にする() {
        assertThat(根拠のあるパッケージ)
                .filteredOn(型 -> "com.example.salesmanagement".equals(型.getPackageName()))
                .singleElement()
                .satisfies(型 -> assertThat(型.getAnnotationOfType(根拠.class).adr()).contains("005"));
    }

    @Test
    void 指しているADRが実在する() throws IOException {
        for (String 番号 : 根拠のあるパッケージ.stream()
                .flatMap(型 -> Stream.of(型.getAnnotationOfType(根拠.class).adr()))
                .toList()) {
            try (DirectoryStream<Path> ファイル = Files.newDirectoryStream(Path.of("../../docs/adr"), 番号 + "-*.md")) {
                assertThat(ファイル).as("ADR-%s", 番号).isNotEmpty();
            }
        }
    }
}
