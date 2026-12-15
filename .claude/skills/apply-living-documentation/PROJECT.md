# apply-living-documentation — 本プロジェクトの取り決め

`SKILL.md` とあわせて読みます。食い違うときは、このファイルを正とします。

## ガイドツアー（2026-12-14 に形式を採用）

文書の形と決まりは `references/guided-tour-template.md` に従います。ここには、本プロジェクトでの具体化だけを書きます。実装の手本は `apps/sales-management/src/test/java/com/example/salesmanagement/shared/annotation/livingdocument/`（生成とそのテスト）です。印のアノテーションは、本体の同じパッケージ `shared.annotation.livingdocument` にあります。

| 項目 | 内容 |
| :--- | :--- |
| 印 | Java は `@GuidedTour(rank, description)`。画面の JavaScript は `// @GuidedTour(rank = 10) 説明` の 1 行。順路は 1 本なので、名前は持たない |
| フロントマター | OKF の `type: Reference`、`title`、`description` |
| 図 | PlantUML。コンパイルしたコードの呼び出し関係から生成する |
| 出力先 | 手元の版は `docs/assets/tour/`、公開の版は CI が `build/tour/` に生成する |
| 入口 | `docs/index.md` の「コードから生成するドキュメント」と `README.md` |

### 「IDE で開く」のリンク

開く場所によって、使える形式が違います。

| 版 | 読む場所 | 形式 |
| :--- | :--- | :--- |
| 手元 | IntelliJ IDEA の Markdown プレビュー | 文書からの相対パス `../../../apps/.../X.java#L16` |
| 公開 | ブラウザ | `jetbrains://idea/navigate/reference?project=practical-application-design&path=<パス>:<行 - 1>:0` |

- IntelliJ IDEA 2026.3.1 の Markdown プレビューは、`jetbrains://` をクリックすると例外になり、何も起きません
- `jetbrains://` の行と桁は 0 から数えます。パスは URL 符号化します

### コマンド

`apps/sales-management/` で実行します。

| コマンド | 生成するもの |
| :--- | :--- |
| `./gradlew guidedTour` | 手元の版（`docs/assets/tour/guided-tour.md`） |
| `./gradlew guidedTour -PtourRef=<コミット>` | 公開の版（`build/tour/guided-tour.md`）。CI が使う |

## サイトシーイング（認証、アーキテクチャ、監査）

文書の形と決まりは `references/sightseeing-template.md` に従います。ここには、本プロジェクトでの具体化だけを書きます。

| 項目 | 内容 |
| :--- | :--- |
| 印 | Java は `@MustSee(topic, description)`。型とパッケージに付ける。画面の JavaScript は `// @MustSee(題材) 説明`、SQL は `-- @MustSee(題材) 説明` の 1 行。適用済みのマイグレーション（`V*.sql`）には付けない（チェックサムが変わる） |
| 題材 | `MustSee.題材` の値（`認証`、`アーキテクチャ`、`監査`）。足すときは、値と、生成の体裁（ファイル名、題、導入）を足す |
| 根拠 | パッケージの見どころには、`@根拠` が指す ADR へのリンクが並ぶ |
| 区画 | 全体（パッケージ）、検査（ArchUnit の規則）、画面、サーバーの層（入口、アプリケーション、共有、ドメイン、データソース）、DB（SQL） |
| 生成 | `guidedTour` タスクが、ガイドツアーと同じフォルダに `sightseeing.md`（認証）と `sightseeing-architecture.md`（アーキテクチャ）、`sightseeing-audit.md`（監査）を作る |

「IDE で開く」のリンクの形式は、ガイドツアーと同じです。

## アーキテクチャのアノテーション

層は `package-info.java` のオニオンの輪（jMolecules）、構成の理由は `@根拠(adr)` で表します。決まりと理由は [ADR-013](../../../docs/adr/013-onion-ring-and-rationale-annotations.md)、ドメインの型の役割は [ADR-012](../../../docs/adr/012-jmolecules-ddd-annotations.md) にあります。

## 生成ドキュメントの公開

JIG、ER 図、ガイドツアーは、`.github/workflows/mkdocs.yml` が生成して公開します。生成物は `docs/assets/` に置き、`.gitignore` の対象にします。
