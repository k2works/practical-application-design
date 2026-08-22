/**
 * インセプションデッキ PowerPoint 生成スクリプト（汎用テンプレート）
 *
 * テンプレート: docs/template/インセプションデッキ.pptx のスライド構成に準拠
 * データソース: docs/strategy/inception-deck.md, docs/strategy/business_architecture.md
 *
 * 使い方:
 *   1. SLIDE_DATA セクションのプレースホルダーをプロジェクト固有の内容に書き換える
 *   2. node .claude/scripts/generate-inception-deck.mjs を実行
 */
import PptxGenJS from "pptxgenjs";
import { writeFileSync } from "fs";
import { resolve } from "path";

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// SLIDE_DATA: プロジェクト固有データ（ここを書き換える）
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
const SLIDE_DATA = {
  // ── メタ情報 ──
  meta: {
    author: "B 社 販売管理システム構築プロジェクト",
    title: "B 社 販売管理システム構築 インセプションデッキ",
    version: "v0.1.0",
    date: "2026-08-22",
    outputFileName: "sales-management-inception-deck_v0.1.0.pptx",
  },

  // ── Slide 1: タイトル ──
  titleSlide: {
    projectName: "B 社 販売管理システム構築",
    subtitle: "強みを最終消費者に届ける「最後の 1 マイル」の基盤",
    deckLabel: "インセプションデッキ",
    organization: "B 社（食肉・食肉加工品の製造・販売）",
  },

  // ── Slide 2: 我われはなぜここにいるのか ──
  whyAreWeHere: {
    subtitle: "売上の 9 割を卸売に依存し、最終消費者に届く仕組みがない",
    bullets: [
      "直営小売店で誰が何を買ったかが残らず、提案は店員の経験頼み。リピートにつなげる仕組みがない",
      "商品が販路ごとにばらばらで、半調理品・ギフトセットなど新商品を登録・販売する流れがない",
      "冷蔵・冷凍在庫が本社・工場で別々に扱われ、冷凍在庫の出口が見えない",
      "EC はモールに出店して埋もれた。自社で顧客との関係を持つ受け皿がない",
      "卸売の受注・カット仕様・提案履歴が営業担当の経験に依存している",
      "販路別（卸売・小売・EC）の売上構成比を追えず、戦略の進み具合を測れない",
    ],
    highlight: "強みを最終消費者に届ける「最後の 1 マイル」に仕組みがない。販売管理システムはその基盤",
  },

  // ── Slide 3: エレベーターピッチ ──
  elevatorPitch: {
    want: "食肉のプロの提案を、来店客・取引先の一人ひとりに届け",
    targetUser: "B 社の店舗スタッフ・卸売営業・専務",
    productName: "B 社販売管理システム",
    category: "商品・顧客・在庫・売上を一つにつなぐ販売管理の基盤",
    keyBenefit: "「誰に何を売り、何を喜ばれたか」を記録し、次の提案と商品開発に活かすこと",
    competitor: "汎用の POS・販売管理パッケージ",
    differentiator:
      "食肉専門店の業務（計量売り・カット仕様・温度帯・ロット期限・調理提案）に合わせた設計と、卸売・小売・EC をまたぐ商品・在庫の一元管理",
  },

  // ── Slide 4: どんな価値をもたらすのか？ ──
  values: {
    rows: [
      ["1", "直営小売店の固定客化", "購買履歴に基づく提案・案内で来店頻度と客単価が上がる（会員比率・リピート率・客単価）"],
      ["2", "販路別売上構成比の可視化と是正", "「卸売 9 割」から「卸売＋直営小売＋EC」への移行を数字で追える（月次構成比）"],
      ["3", "新商品を素早く市場に出す", "企画 → 商品登録 → 販売 → 反応記録のサイクルが回る（登録数・販売開始までの日数）"],
      ["4", "在庫の一元管理と冷凍在庫の消化", "冷蔵・冷凍、原料・製品の数量と期限が見え、廃棄と機会損失が減る"],
      ["5", "卸売業務の属人化解消", "取引先ごとのカット仕様・提案履歴が共有され、誰でも同じ品質で受注・納品できる"],
      ["6", "事業承継の基盤", "専務が最終消費者事業を数字で把握し主導できる（経営会議で販路別 KPI）"],
    ],
  },

  // ── Slide 5: やらないことリスト ──
  scope: {
    inScope: [
      "商品管理（食肉・加工品・総菜・半調理品・ギフトセット構成）",
      "顧客管理（最終消費者の購買履歴・嗜好・案内）",
      "店頭販売（計量売り・顧客紐づけ・売上計上）",
      "在庫管理（冷蔵・冷凍／ロット・期限／引当・棚卸）",
      "商品開発支援（企画→試作→商品登録）",
      "EC 注文取込（SaaS からの取込・引当・出荷指示）",
      "卸売受注・製造指示・出荷納品・請求データ",
      "販路別売上分析（卸売・小売・EC の構成比）",
    ],
    outOfScope: [
      "会計（仕訳・財務諸表・入金消込）— 会計ソフトに連携",
      "給与・人事・勤怠 — SaaS を利用",
      "生産管理の工程詳細（進捗・設備・歩留まり）",
      "EC サイトそのものの構築 — SaaS を利用",
      "OEM 契約・相手先ブランド管理",
      "仕入先への発注業務の自動化",
    ],
    decideLater: [
      "店頭販売の入力手段（POS SaaS 連携か簡易レジ画面か）",
      "EC 基盤と連携方式（API / CSV、在庫連動）",
      "製造指示と工場の境界（自動生成の粒度）",
      "顧客の識別方法（会員カード・アプリ・電話番号）",
      "請求・入金の範囲（請求書発行をどちらで行うか）",
    ],
  },

  // ── Slide 6: プロジェクトコミュニティ ──
  stakeholders: {
    rows: [
      ["社長", "スポンサー。卸売事業と仕入を統括", "投資対効果、卸売の品質・信頼を損なわないこと、承継の円滑化"],
      ["専務（後継者）", "プロダクトオーナー（仮定）。最終消費者事業の責任者", "販路別の数字が見えること、新商品を素早く出せること、現場が使うこと"],
      ["卸売営業", "取引先への提案・受注・納品", "受注入力の手間が増えないこと、カット仕様・提案履歴が引き継げること"],
      ["店舗スタッフ（パート含む）", "対面販売・調理提案・購買履歴の記録", "接客の流れを止めない操作性、短い教育で使えること"],
      ["職人・工場スタッフ", "製造指示に従った加工、在庫の入出庫", "指示が明確で紙と二重にならないこと、在庫の数え方が現場に合うこと"],
      ["経理（管理部門）", "売上・請求・仕入データの会計連携", "会計ソフトとの整合、月次締めの手戻りがないこと"],
      ["来店客・EC 顧客・取引先", "最終消費者・卸売先", "提案の質、確実な納品・配送、個人情報の扱い"],
      ["開発チーム", "設計・実装・運用支援", "要件の優先順位が明確なこと、PO の判断が早いこと"],
    ],
  },

  // ── Slide 7: 技術的な解決策の概要 ──
  technicalSolution: {
    externalChannels: [
      { name: "直営小売店（タブレット）" },
      { name: "POS・レジ SaaS（連携候補）" },
      { name: "自社ブランド EC（SaaS）" },
    ],
    systemName: "B 社 販売管理システム（クラウド Web アプリケーション）",
    modules: [
      "店頭販売",
      "顧客管理",
      "EC 注文取込",
      "商品管理",
      "在庫管理（冷蔵・冷凍）",
      "商品開発支援",
      "卸売受注・製造指示",
      "出荷・納品・請求データ",
      "販路別売上・構成比",
    ],
    externalServices: [
      { name: "会計ソフト（売上・請求）" },
      { name: "配送業者（温度帯配送）" },
      { name: "EC 決済・配送連携" },
    ],
    techNote: "コアは自社設計（DDD・TDD）、汎用領域は SaaS 連携。商品・在庫は全販路共通モデル。45 名で運用できる簡便さを優先",
  },

  // ── Slide 8: 夜も眠れなくなるような問題 ──
  risks: {
    rows: [
      ["1", "PO（専務）が兼務で判断の時間を取れない", "高", "週次の固定レビュー枠。「後で決めること」に決定期限を設ける"],
      ["2", "現場（パート・職人）が使わず紙と二重運用になる", "高", "現場と画面を一緒に作る。教育 30 分で使えることを受け入れ基準に"],
      ["3", "食肉業務（計量売り・カット仕様・温度帯・期限）のモデル化が複雑", "高", "ドメインモデル設計を Phase 0 で先行。直営店の計量売りとギフトから始める"],
      ["4", "販売管理が「全部入り」に膨らむ", "中", "スコープ外リストを守る。追加要望はリリース後の候補として記録"],
      ["5", "EC・POS・会計の外部連携仕様が決まらない／変わる", "中", "連携は疎結合（取込・出力）に限定。各 Phase 着手前に連携先を決定"],
      ["6", "事業承継期で社長と専務の判断が食い違う", "中", "社長＝スポンサー、専務＝PO と役割を明確化。ビジネスプリンシプルを判断基準に"],
      ["7", "顧客情報のセキュリティ・個人情報", "中", "最小限の項目から始め、権限管理と監査ログを MVP に含める"],
      ["8", "投資対効果が見えず途中で止まる", "中", "Phase ごとに測れる効果を定め、レビューして継続判断"],
    ],
  },

  // ── Slide 9: 俺たちの "A チーム" ──
  team: {
    rows: [
      ["プロダクトオーナー", "1 名（専務）", "週 1 日相当。業務知識、優先順位の判断"],
      ["開発者", "2 名（専任）", "Web アプリ設計・実装、DDD・TDD、クラウド"],
      ["UI デザイン・QA 兼務", "1 名（50%）", "現場向け画面設計、受け入れテスト"],
      ["業務アドバイザー", "3 名（随時）", "店舗スタッフ・卸売営業・工場の各代表。現場の業務知識、受け入れ確認"],
    ],
    highlight: "約 11 か月・約 21 人月（開発費 約 2,100 万円、MVP のみ約 900 万円）＋ SaaS 月額 5〜15 万円 — すべて仮定、要件定義後に見直す",
  },

  // ── Slide 10: 期間を見極める ──
  timeline: {
    totalWeeks: 47,
    phases: [
      {
        name: "Phase 0: 要件定義・設計",
        desc: "RDRA・ドメインモデル・UI 設計・連携先決定",
        weeksLabel: "8 週間",
        weeks: 8,
      },
      {
        name: "Phase 1: MVP（直営小売店）",
        desc: "商品管理・顧客管理・店頭販売",
        weeksLabel: "13 週間",
        weeks: 13,
      },
      {
        name: "Phase 2: 在庫・商品開発・EC",
        desc: "在庫管理・商品開発支援・EC 注文取込",
        weeksLabel: "13 週間",
        weeks: 13,
      },
      {
        name: "Phase 3: 卸売・分析",
        desc: "卸売受注・製造指示・納品・請求・販路別分析",
        weeksLabel: "13 週間",
        weeks: 13,
      },
    ],
    mvpAfterPhase: 1,
  },

  // ── Slide 11: トレードオフ・スライダー ──
  tradeoffs: {
    sliders: [
      { label: "機能をぜんぶ揃える（スコープ）", level: 1 },
      { label: "予算内に収める（予算）", level: 2 },
      { label: "期日を死守する（時間）", level: 3 },
      { label: "高い品質、少ない欠陥（品質）", level: 4 },
    ],
    qualityPriorities: [
      ["1", "使いやすさ（現場）", "パート・職人が短い教育で使えなければデータが溜まらない"],
      ["2", "データの整合性", "商品・在庫・売上の一元管理が価値の源泉。食品のロット・期限は落とさない"],
      ["3", "変更容易性", "Phase を重ねて卸売・EC を後から足せる構造にする"],
      ["4", "セキュリティ・可用性", "顧客情報の権限管理・監査ログは MVP から。営業時間中は止めない"],
    ],
  },

  // ── Slide 12: 初回のリリースに必要なもの ──
  initialRelease: {
    highlight: "MVP：直営小売店で商品・顧客・店頭販売が動く（2027 年 2 月末・仮定）",
    mvpScope: [
      "商品管理（食肉の計量売り単位、加工品、総菜、ギフトセット構成）",
      "顧客管理（登録、購買履歴、提案内容の記録、案内先）",
      "店頭販売（販売記録と顧客の紐づけ、売上計上）",
      "権限管理と監査ログ（顧客情報を扱うため）",
      "店舗スタッフ向けの操作説明（30 分で使えることを受け入れ基準に）",
    ],
    releaseStrategy: [
      "直営小売店から始め、在庫・EC → 卸売へ段階的に拡張（商品・在庫モデルは最初から全販路共通）",
      "Phase ごとに測れる効果（固定客化・構成比・在庫消化）を確認して継続判断",
      "外部連携（POS・EC・会計）は疎結合に限定し、各 Phase 着手前に連携先を決定",
    ],
  },
};

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// テーマ設定（テンプレートから抽出）
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
const COLORS = {
  black: "000000",
  white: "FFFFFF",
  darkBlue: "333399",
  teal: "009999",
  lightTeal: "BBE0E3",
  paleBlue: "DAEDEF",
  green: "99CC00",
  gray: "808080",
  lightGray: "D0D0D0",
  orange: "FF6600",
  red: "CC3333",
  yellow: "FFCC00",
};

const FONT = {
  title: "Yu Gothic",
  body: "Yu Gothic",
  code: "Courier New",
};

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// ヘルパー関数
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
function addTitle(slide, text) {
  slide.addText(text, {
    x: 0.5,
    y: 0.2,
    w: 9.0,
    h: 1.0,
    fontSize: 28,
    fontFace: FONT.title,
    bold: true,
    color: COLORS.darkBlue,
  });
}

function addSubtitle(slide, text) {
  slide.addText(text, {
    x: 0.5,
    y: 1.1,
    w: 9.0,
    h: 0.5,
    fontSize: 14,
    fontFace: FONT.body,
    color: COLORS.gray,
  });
}

function addBullets(slide, items, opts = {}) {
  const top = opts.y ?? 1.6;
  const textRows = items.map((item) => ({
    text: item,
    options: {
      fontSize: opts.fontSize ?? 14,
      fontFace: FONT.body,
      color: opts.color ?? COLORS.black,
      bullet: { type: "bullet" },
      paraSpaceAfter: 6,
    },
  }));
  slide.addText(textRows, {
    x: opts.x ?? 0.7,
    y: top,
    w: opts.w ?? 8.6,
    h: opts.h ?? 5.5 - (top - 1.0),
    valign: "top",
  });
}

function addTable(slide, header, rows, opts = {}) {
  const top = opts.y ?? 1.8;
  const tableData = [
    header.map((h) => ({
      text: h,
      options: {
        bold: true,
        fontSize: 11,
        fontFace: FONT.body,
        color: COLORS.white,
        fill: { color: COLORS.darkBlue },
        align: "left",
        valign: "middle",
      },
    })),
    ...rows.map((row) =>
      row.map((cell) => ({
        text: cell,
        options: {
          fontSize: 10,
          fontFace: FONT.body,
          color: COLORS.black,
          align: "left",
          valign: "top",
        },
      }))
    ),
  ];
  slide.addTable(tableData, {
    x: opts.x ?? 0.5,
    y: top,
    w: opts.w ?? 9.0,
    colW: opts.colW,
    border: { type: "solid", pt: 0.5, color: COLORS.lightGray },
    rowH: opts.rowH,
    autoPage: false,
  });
}

function addHighlightBox(slide, text, opts = {}) {
  slide.addText(text, {
    x: opts.x ?? 0.5,
    y: opts.y ?? 1.5,
    w: opts.w ?? 9.0,
    h: opts.h ?? 1.0,
    fontSize: opts.fontSize ?? 16,
    fontFace: FONT.body,
    color: COLORS.darkBlue,
    bold: true,
    fill: { color: COLORS.paleBlue },
    align: "center",
    valign: "middle",
  });
}

function addSliderBar(slide, label, level, y) {
  const barX = 3.5;
  const barW = 5.0;
  const segW = barW / 4;

  slide.addText(label, {
    x: 0.5,
    y,
    w: 3.0,
    h: 0.45,
    fontSize: 11,
    fontFace: FONT.body,
    color: COLORS.black,
    valign: "middle",
  });

  for (let i = 0; i < 4; i++) {
    const isFilled = i < level;
    slide.addShape("rect", {
      x: barX + i * segW,
      y: y + 0.05,
      w: segW - 0.05,
      h: 0.35,
      fill: { color: isFilled ? COLORS.darkBlue : COLORS.lightGray },
      line: { color: COLORS.gray, width: 0.5 },
    });
  }

  slide.addText("MIN", {
    x: barX - 0.05,
    y: y + 0.38,
    w: 0.5,
    h: 0.2,
    fontSize: 7,
    fontFace: FONT.body,
    color: COLORS.gray,
  });
  slide.addText("MAX", {
    x: barX + barW - 0.45,
    y: y + 0.38,
    w: 0.5,
    h: 0.2,
    fontSize: 7,
    fontFace: FONT.body,
    color: COLORS.gray,
  });
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// スライド生成
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
async function main() {
  const { meta } = SLIDE_DATA;

  const pptx = new PptxGenJS();
  pptx.defineLayout({ name: "SCREEN_4x3", width: 10, height: 7.5 });
  pptx.layout = "SCREEN_4x3";
  pptx.author = meta.author;
  pptx.title = meta.title;

  // ─── Slide 1: タイトル ───
  {
    const d = SLIDE_DATA.titleSlide;
    const slide = pptx.addSlide();
    slide.background = { color: COLORS.darkBlue };
    slide.addText(
      [
        {
          text: d.projectName,
          options: {
            fontSize: 48,
            fontFace: FONT.title,
            bold: true,
            color: COLORS.white,
            breakLine: true,
          },
        },
        {
          text: d.subtitle,
          options: {
            fontSize: 28,
            fontFace: FONT.title,
            color: COLORS.lightTeal,
            breakLine: true,
          },
        },
        {
          text: d.deckLabel,
          options: {
            fontSize: 24,
            fontFace: FONT.title,
            color: COLORS.white,
            breakLine: true,
          },
        },
      ],
      { x: 1.0, y: 1.5, w: 8.0, h: 3.5, align: "center", valign: "middle" }
    );
    slide.addText(d.organization, {
      x: 1.0,
      y: 5.5,
      w: 8.0,
      h: 0.5,
      fontSize: 16,
      fontFace: FONT.body,
      color: COLORS.lightTeal,
      align: "center",
    });
    slide.addText(`${meta.version} | ${meta.date}`, {
      x: 1.0,
      y: 6.2,
      w: 8.0,
      h: 0.4,
      fontSize: 12,
      fontFace: FONT.body,
      color: COLORS.gray,
      align: "center",
    });
  }

  // ─── Slide 2: 我われはなぜここにいるのか ───
  {
    const d = SLIDE_DATA.whyAreWeHere;
    const slide = pptx.addSlide();
    addTitle(slide, "我われはなぜここにいるのか");
    addSubtitle(slide, d.subtitle);
    addBullets(slide, d.bullets);
    addHighlightBox(slide, d.highlight, {
      y: 5.8,
      h: 0.7,
      fontSize: 14,
    });
  }

  // ─── Slide 3: エレベーターピッチ ───
  {
    const d = SLIDE_DATA.elevatorPitch;
    const slide = pptx.addSlide();
    addTitle(slide, "エレベーターピッチ");

    const bold = {
      fontSize: 14,
      fontFace: FONT.body,
      color: COLORS.darkBlue,
      bold: true,
    };
    const normal = {
      fontSize: 14,
      fontFace: FONT.body,
      color: COLORS.black,
    };

    const pitchParts = [
      { text: d.want, options: bold },
      { text: " したい\n", options: normal },
      { text: d.targetUser, options: bold },
      { text: " 向けの、\n", options: normal },
      { text: d.productName, options: bold },
      { text: " というプロダクトは、\n", options: normal },
      { text: d.category, options: bold },
      { text: " です。\nこれは ", options: normal },
      { text: d.keyBenefit, options: bold },
      { text: " ができ、\n", options: normal },
      { text: d.competitor, options: bold },
      { text: " とは違って、\n", options: normal },
      { text: d.differentiator, options: bold },
      { text: " が備わっている。", options: normal },
    ];

    slide.addText(pitchParts, {
      x: 0.8,
      y: 1.5,
      w: 8.4,
      h: 4.5,
      fill: { color: COLORS.paleBlue },
      valign: "middle",
      paraSpaceAfter: 8,
    });
  }

  // ─── Slide 4: どんな価値をもたらすのか？ ───
  {
    const d = SLIDE_DATA.values;
    const slide = pptx.addSlide();
    addTitle(slide, "どんな価値をもたらすのか？");
    addTable(
      slide,
      ["#", "ビジネス目標", "期待される効果"],
      d.rows,
      { colW: [0.4, 3.0, 5.6] }
    );
  }

  // ─── Slide 5: やらないことリスト ───
  {
    const d = SLIDE_DATA.scope;
    const slide = pptx.addSlide();
    addTitle(slide, "やらないことリスト");
    addSubtitle(slide, "スコープの範囲");

    const colW = 2.85;
    const colGap = 0.15;
    const cols = [
      { title: "やる（スコープ内）", color: COLORS.teal, items: d.inScope },
      { title: "やらない（スコープ外）", color: COLORS.red, items: d.outOfScope },
      { title: "あとで決める", color: COLORS.orange, items: d.decideLater },
    ];

    cols.forEach((col, i) => {
      const x = 0.5 + i * (colW + colGap);
      slide.addText(col.title, {
        x,
        y: 1.7,
        w: colW,
        h: 0.45,
        fontSize: 13,
        fontFace: FONT.body,
        bold: true,
        color: COLORS.white,
        fill: { color: col.color },
        align: "center",
        valign: "middle",
      });
      const bullets = col.items.map((item) => ({
        text: item,
        options: {
          fontSize: 11,
          fontFace: FONT.body,
          color: COLORS.black,
          bullet: { type: "bullet" },
          paraSpaceAfter: 4,
        },
      }));
      slide.addText(bullets, {
        x,
        y: 2.2,
        w: colW,
        h: 4.8,
        valign: "top",
      });
    });
  }

  // ─── Slide 6: プロジェクトコミュニティ ───
  {
    const d = SLIDE_DATA.stakeholders;
    const slide = pptx.addSlide();
    addTitle(slide, "プロジェクトコミュニティ");
    addSubtitle(slide, "主なステークホルダーと関心事");
    addTable(
      slide,
      ["ステークホルダー", "役割", "主な関心事"],
      d.rows,
      { y: 1.7, colW: [2.0, 2.2, 4.8] }
    );
  }

  // ─── Slide 7: 技術的な解決策の概要 ───
  {
    const d = SLIDE_DATA.technicalSolution;
    const slide = pptx.addSlide();
    addTitle(slide, "技術的な解決策の概要");

    const boxH = 0.5;

    // 上部: 外部チャネル
    const channelCount = d.externalChannels.length;
    const channelW = Math.min(2.0, (9.0 - 0.2 * (channelCount - 1)) / channelCount);
    const channelGap = channelCount > 1 ? (9.0 - channelW * channelCount) / (channelCount - 1) : 0;
    d.externalChannels.forEach((ch, i) => {
      const x = 0.5 + i * (channelW + channelGap);
      slide.addShape("rect", {
        x,
        y: 1.5,
        w: channelW,
        h: boxH,
        fill: { color: COLORS.lightTeal },
        line: { color: COLORS.teal, width: 1 },
      });
      slide.addText(ch.name, {
        x,
        y: 1.5,
        w: channelW,
        h: boxH,
        fontSize: 10,
        fontFace: FONT.body,
        color: COLORS.black,
        align: "center",
        valign: "middle",
      });
    });

    // 接続ラベル
    slide.addText("API", {
      x: 4.0,
      y: 2.05,
      w: 1.0,
      h: 0.3,
      fontSize: 9,
      fontFace: FONT.body,
      color: COLORS.gray,
      align: "center",
    });

    // 中央: メインシステム
    slide.addShape("rect", {
      x: 0.5,
      y: 2.5,
      w: 9.0,
      h: 2.8,
      fill: { color: "F8F8FF" },
      line: { color: COLORS.darkBlue, width: 2 },
    });
    slide.addText(d.systemName, {
      x: 0.5,
      y: 2.5,
      w: 9.0,
      h: 0.4,
      fontSize: 12,
      fontFace: FONT.body,
      bold: true,
      color: COLORS.darkBlue,
      align: "center",
    });

    // 内部モジュール
    d.modules.forEach((name, i) => {
      const row = Math.floor(i / 4);
      const col = i % 4;
      slide.addShape("roundRect", {
        x: 0.8 + col * 2.15,
        y: 3.0 + row * 0.7,
        w: 1.95,
        h: 0.55,
        fill: { color: COLORS.darkBlue },
        rectRadius: 0.05,
      });
      slide.addText(name, {
        x: 0.8 + col * 2.15,
        y: 3.0 + row * 0.7,
        w: 1.95,
        h: 0.55,
        fontSize: 10,
        fontFace: FONT.body,
        color: COLORS.white,
        align: "center",
        valign: "middle",
      });
    });

    // 下部: 外部連携先
    const svcCount = d.externalServices.length;
    const svcW = Math.min(2.0, (9.0 - 0.2 * (svcCount - 1)) / svcCount);
    const svcGap = svcCount > 1 ? (9.0 - svcW * svcCount) / (svcCount - 1) : 0;
    d.externalServices.forEach((svc, i) => {
      const x = 0.5 + i * (svcW + svcGap);
      slide.addShape("rect", {
        x,
        y: 5.6,
        w: svcW,
        h: boxH,
        fill: { color: "FFF3E0" },
        line: { color: COLORS.orange, width: 1 },
      });
      slide.addText(svc.name, {
        x,
        y: 5.6,
        w: svcW,
        h: boxH,
        fontSize: 10,
        fontFace: FONT.body,
        color: COLORS.black,
        align: "center",
        valign: "middle",
      });
    });

    // 技術方針ノート
    slide.addText(d.techNote, {
      x: 0.5,
      y: 6.4,
      w: 9.0,
      h: 0.4,
      fontSize: 10,
      fontFace: FONT.body,
      color: COLORS.gray,
      align: "center",
    });
  }

  // ─── Slide 8: 夜も眠れなくなるような問題 ───
  {
    const d = SLIDE_DATA.risks;
    const slide = pptx.addSlide();
    addTitle(slide, "夜も眠れなくなるような問題は何だろう？");
    addTable(
      slide,
      ["#", "リスク", "影響度", "対策"],
      d.rows,
      { colW: [0.4, 3.0, 0.8, 4.8] }
    );
  }

  // ─── Slide 9: 俺たちの "A チーム" ───
  {
    const d = SLIDE_DATA.team;
    const slide = pptx.addSlide();
    addTitle(slide, '俺たちの "A チーム"');
    addTable(
      slide,
      ["役割", "人数", "備考"],
      d.rows,
      { y: 1.8, colW: [2.5, 1.5, 5.0] }
    );
    addHighlightBox(slide, d.highlight, { y: 4.0, h: 0.8, fontSize: 14 });
  }

  // ─── Slide 10: 期間を見極める ───
  {
    const d = SLIDE_DATA.timeline;
    const slide = pptx.addSlide();
    addTitle(slide, "期間を見極める");

    const barStartX = 0.5;
    const barMaxW = 9.0;
    const phaseWeeks = d.phases.map((p) => p.weeks);

    d.phases.forEach((phase, i) => {
      const y = 1.8 + i * 1.0;
      const startWeek = phaseWeeks.slice(0, i).reduce((a, b) => a + b, 0);
      const x = barStartX + (startWeek / d.totalWeeks) * barMaxW;
      const w = (phaseWeeks[i] / d.totalWeeks) * barMaxW;
      const fillColor = i % 2 === 0 ? COLORS.lightTeal : COLORS.teal;

      slide.addShape("rect", {
        x,
        y,
        w,
        h: 0.45,
        fill: { color: fillColor },
        line: { color: COLORS.teal, width: 1 },
      });
      slide.addText(phase.name, {
        x,
        y,
        w,
        h: 0.45,
        fontSize: 10,
        fontFace: FONT.body,
        bold: true,
        color: COLORS.darkBlue,
        align: "center",
        valign: "middle",
      });
      slide.addText(`${phase.desc}（${phase.weeksLabel}）`, {
        x,
        y: y + 0.45,
        w,
        h: 0.35,
        fontSize: 8,
        fontFace: FONT.body,
        color: COLORS.gray,
        align: "center",
      });
    });

    // MVP マーカー
    if (d.mvpAfterPhase != null) {
      const mvpWeeks = phaseWeeks
        .slice(0, d.mvpAfterPhase + 1)
        .reduce((a, b) => a + b, 0);
      const mvpX = barStartX + (mvpWeeks / d.totalWeeks) * barMaxW;
      slide.addShape("line", {
        x: mvpX,
        y: 1.5,
        w: 0,
        h: 5.0,
        line: { color: COLORS.red, width: 2, dashType: "dash" },
      });
      slide.addText("MVP\nリリース", {
        x: mvpX - 0.5,
        y: 6.5,
        w: 1.2,
        h: 0.5,
        fontSize: 10,
        fontFace: FONT.body,
        bold: true,
        color: COLORS.red,
        align: "center",
      });
    }

    slide.addText("あくまで推測であって、確約するものではありません。", {
      x: 0.5,
      y: 7.0,
      w: 9.0,
      h: 0.3,
      fontSize: 9,
      fontFace: FONT.body,
      color: COLORS.gray,
      align: "right",
    });
  }

  // ─── Slide 11: トレードオフ・スライダー ───
  {
    const d = SLIDE_DATA.tradeoffs;
    const slide = pptx.addSlide();
    addTitle(slide, "トレードオフ・スライダー");

    d.sliders.forEach((s, i) => {
      addSliderBar(slide, s.label, s.level, 1.8 + i * 0.7);
    });

    const qualityY = 1.8 + d.sliders.length * 0.7 + 0.3;
    slide.addText("品質特性の優先順位", {
      x: 0.5,
      y: qualityY,
      w: 9.0,
      h: 0.4,
      fontSize: 14,
      fontFace: FONT.body,
      bold: true,
      color: COLORS.darkBlue,
    });

    addTable(
      slide,
      ["優先度", "品質特性", "理由"],
      d.qualityPriorities,
      { y: qualityY + 0.4, colW: [0.8, 1.8, 6.4] }
    );
  }

  // ─── Slide 12: 初回のリリースに必要なもの ───
  {
    const d = SLIDE_DATA.initialRelease;
    const slide = pptx.addSlide();
    addTitle(slide, "初回のリリースに必要なもの");

    addHighlightBox(slide, d.highlight, { y: 1.5, h: 0.7, fontSize: 16 });

    slide.addText("MVP スコープ", {
      x: 0.5,
      y: 2.5,
      w: 9.0,
      h: 0.4,
      fontSize: 14,
      fontFace: FONT.body,
      bold: true,
      color: COLORS.darkBlue,
    });

    addBullets(slide, d.mvpScope, { y: 2.9, h: 2.5, fontSize: 13 });

    slide.addText("リリース戦略", {
      x: 0.5,
      y: 5.2,
      w: 9.0,
      h: 0.4,
      fontSize: 14,
      fontFace: FONT.body,
      bold: true,
      color: COLORS.darkBlue,
    });

    addBullets(slide, d.releaseStrategy, { y: 5.6, h: 1.5, fontSize: 12 });
  }

  // ─── 保存 ───
  const outputPath = resolve(`docs/strategy/slide/${meta.outputFileName}`);
  const dataBuffer = await pptx.write({ outputType: "nodebuffer" });
  writeFileSync(outputPath, dataBuffer);
  console.log("Generated:", outputPath);
}

main().catch(console.error);
