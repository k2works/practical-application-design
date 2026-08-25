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
    author: "C 社 生産管理システム構築プロジェクト",
    title: "C 社 生産管理システム構築 インセプションデッキ",
    version: "v0.1.0",
    date: "2026-08-25",
    outputFileName: "production-management-inception-deck_v0.1.0.pptx",
  },

  // ── Slide 1: タイトル ──
  titleSlide: {
    projectName: "C 社 生産管理システム構築",
    subtitle: "小ロット・短納期に応える生産管理体制への転換",
    deckLabel: "インセプションデッキ",
    organization: "C 社（金属製品製造業、従業員 60 名）",
  },

  // ── Slide 2: 我われはなぜここにいるのか ──
  whyAreWeHere: {
    subtitle: "X 社の週次発注・7 日納期・小ロットは、現在の生産管理では守れない",
    bullets: [
      "生産計画がプレス加工だけ：部品組付・仕上は終了順。大ロット前提の基準日程で 7 日納期を保証できない",
      "段取が長時間・一人作業：小ロット化で段取比率が上がり、プレス加工の能力がさらに落ちる",
      "余剰在庫が構造的に発生：発注ロットが縮小しても従来ロットで加工し、確定受注以外を在庫",
      "情報共有が紙ベース：受注・計画・進捗・在庫が分断され、週次の計画更新ができない",
      "金型製作期間がばらつく：2 週間〜1 か月。仕様確認の遅れ、設計変更、設計課の兼務",
    ],
    highlight: "強み（金型技術・品質）は十分ある。欠けているのは「価値を流す仕組み」",
  },

  // ── Slide 3: エレベーターピッチ ──
  elevatorPitch: {
    want: "X 社の週次発注に 7 日納期で応え、二本目の柱を定着",
    targetUser: "生産管理課・製造課・資材課・営業",
    productName: "C 社 生産管理システム",
    category: "受注から納品までを一本の流れにする生産管理システム",
    keyBenefit: "卸の月次依頼と X 社の週次発注を同じ受注として扱い、全工程をロット単位で計画し、実績を日次で戻して在庫と突き合わせること",
    competitor: "紙と Excel、プレス加工だけの月度計画",
    differentiator: "需要計画・製品在庫・工程実績・段取時間を一元に持ち、7 日納期と欠品防止を計画で保証する仕組み",
  },

  // ── Slide 4: どんな価値をもたらすのか？ ──
  values: {
    rows: [
      ["1", "X 社の 7 日納期を安定して守り、二本目の柱を定着させる", "納期遵守率 98% 以上、欠品ゼロ（仮定）"],
      ["2", "余剰在庫を減らす", "製品在庫（確定受注超過分）を半減"],
      ["3", "段取時間を短縮し、小ロットでも能力を確保する", "段取時間を 50% 短縮（外段取化・複数人化）"],
      ["4", "金型製作期間を短縮し、ばらつきを縮める", "平均 2 週間以内、最長 3 週間"],
      ["5", "紙の転記・伝達をなくす", "受注〜納品の紙帳票を廃止、計画更新を週次化"],
      ["6", "ベテランの技能を組織に移す", "技能マップ整備、若手の担当工程を拡大"],
    ],
  },

  // ── Slide 5: やらないことリスト ──
  scope: {
    inScope: [
      "受注管理（卸の月次依頼、X 社の週次発注ファイル取込）",
      "製品・金型・顧客・工程マスタ",
      "全工程の生産計画（ロット単位、週次更新）",
      "工程実績（加工数・段取時間）と進捗",
      "製品在庫・出荷（納品指定日 / 7 日納期）",
      "Phase 2：需要計画・能力計画、資材所要・調達",
      "Phase 3：金型製作案件管理、技能承継記録、品質記録",
    ],
    outOfScope: [
      "3D CAD の導入・設計データ管理",
      "会計・給与（パッケージ利用）",
      "X 社との EDI 接続（ファイル取込から）",
      "板金加工製品の詳細工程管理",
      "設備の自動データ収集（IoT）",
      "段取改善（SMED）活動そのもの",
    ],
    decideLater: [
      "現場入力の端末（PC / タブレット / バーコード）",
      "X 社の発注・販売予測のファイル形式",
      "生産計画の立案方式（手動 → 自動）",
      "在庫の管理単位（製品 × ロット / 製品）",
      "ホスティング（クラウド / 社内）",
    ],
  },

  // ── Slide 6: プロジェクトコミュニティ ──
  stakeholders: {
    rows: [
      ["社長", "意思決定者・PO（仮定）", "X 社事業の成功、二本目の柱の定着、投資対効果"],
      ["生産管理課", "中核ユーザー", "全工程の計画、進捗と在庫の可視化、週次更新の負荷"],
      ["プレス加工課・製品仕上課", "現場ユーザー", "工程実績入力が短時間で済むこと、段取順の明確さ"],
      ["資材課", "ユーザー", "資材所要の早期把握、入荷と在庫の一致"],
      ["設計課・金型製作課", "ユーザー（Phase 3）", "案件日程の可視化、設計変更の影響、技能承継の記録"],
      ["営業・管理部門", "ユーザー", "受注・販売予測の取込、出荷指示、X 社との窓口"],
      ["X 社", "外部・顧客", "7 日納期の遵守、欠品防止、発注データの取り扱い"],
      ["卸売企業 2 社", "外部・顧客", "納品指定日の遵守、金型製作期間の短縮"],
    ],
  },

  // ── Slide 7: 技術的な解決策の概要 ──
  technicalSolution: {
    externalChannels: [
      { name: "X 社（発注データ・販売予測）" },
      { name: "卸売企業 2 社（月次生産依頼）" },
      { name: "現場端末（PC / タブレット）" },
    ],
    systemName: "C 社 生産管理システム（コアは自社設計）",
    modules: [
      "受注管理",
      "生産計画（全工程）",
      "工程実績・進捗",
      "製品在庫・出荷",
      "需要計画・能力計画",
      "資材所要・調達",
      "金型製作案件管理",
      "技能承継記録",
    ],
    externalServices: [
      { name: "会計・給与パッケージ" },
      { name: "材料サプライヤー（発注）" },
      { name: "クラウド基盤（仮定）" },
    ],
    techNote: "Web アプリを自社設計。製品・金型・在庫は一元化し、X 社連携はファイル取込から。現場入力は最小項目で",
  },

  // ── Slide 8: 夜も眠れなくなるような問題 ──
  risks: {
    rows: [
      ["1", "現場が工程実績を入力しない・入力が遅れる", "高", "入力を最小項目に。Phase 0 で画面を試作し入力時間を測る。段取記録が改善に使えることを示す"],
      ["2", "生産計画ロジックが現場の実態に合わない", "高", "Phase 1 は手動計画（突合と可視化）から。実績が溜まってから自動立案を判断"],
      ["3", "段取短縮が進まず小ロットで能力不足", "高", "システム外の改善活動と並行。段取時間の記録で効果を可視化"],
      ["4", "X 社との発注・販売予測の形式が決まらない", "中", "Phase 0 で取り決め。決まらなければ手入力で開始"],
      ["5", "X 社事業の開始が早く、システムが間に合わない", "中", "MVP を受注・計画・実績・在庫・出荷に絞る。移行期間は Excel 併用"],
      ["6", "生産管理課の範囲拡大に人員・スキルが追いつかない", "中", "組織変更を社長判断で先行。計画担当を明確化"],
      ["7", "ベテラン技能者の引退が技能承継より早い", "中", "技能マップを Phase 3 を待たず紙でも作る"],
      ["8", "60 名の会社で運用担当が確保できない", "中", "クラウド前提で運用負荷を下げ、営業・管理部門に運用役割を置く"],
    ],
  },

  // ── Slide 9: 俺たちの "A チーム" ──
  team: {
    rows: [
      ["プロダクトオーナー", "1 名", "社長（代理：生産管理課長）。週 1 日相当"],
      ["開発者", "2 名", "専任。Web 設計・実装、DDD・TDD、クラウド"],
      ["UI デザイン・QA 兼務", "1 名（50%）", "現場向け画面設計、受け入れテスト"],
      ["業務アドバイザー", "4 名", "生産管理課・プレス加工課・資材課・金型製作課から各 1 名、随時"],
    ],
    highlight: "約 11 か月・約 21 人月、開発費約 2,100 万円（MVP のみ約 900 万円）。数字はすべて仮定",
  },

  // ── Slide 10: 期間を見極める ──
  timeline: {
    totalWeeks: 47,
    phases: [
      { name: "Phase 0: 要件定義・設計", desc: "RDRA・モデル・UI 試作・X 社連携形式", weeksLabel: "8 週間", weeks: 8 },
      { name: "Phase 1: MVP", desc: "受注・全工程計画・実績・在庫・出荷", weeksLabel: "13 週間", weeks: 13 },
      { name: "Phase 2: 需要計画・資材", desc: "需要計画・能力計画・資材所要・調達", weeksLabel: "13 週間", weeks: 13 },
      { name: "Phase 3: 金型・技能・品質", desc: "金型製作案件・技能承継・品質・会計連携", weeksLabel: "13 週間", weeks: 13 },
    ],
    mvpAfterPhase: 1,
  },

  // ── Slide 11: トレードオフ・スライダー ──
  tradeoffs: {
    sliders: [
      { label: "機能をぜんぶ揃える（スコープ）", level: 1 },
      { label: "予算内に収める（予算）", level: 3 },
      { label: "期日を死守する（時間）", level: 4 },
      { label: "高い品質、少ない欠陥（品質）", level: 3 },
    ],
    qualityPriorities: [
      ["1", "使用性", "現場入力の簡便さ。入力されなければすべてが崩れる"],
      ["2", "正確性", "在庫・実績・納期。7 日納期と欠品防止の根拠"],
      ["3", "変更容易性", "計画ロジック（手動 → 自動）と連携（ファイル → EDI）が段階的に変わる"],
    ],
  },

  // ── Slide 12: 初回のリリースに必要なもの ──
  initialRelease: {
    highlight: "MVP：X 社の週次発注を取り込み、在庫と突合し、全工程を計画し、実績を記録し、7 日以内に出荷する（2027 年 2 月末、仮定）",
    mvpScope: [
      "製品・金型・顧客・納品先・工程マスタ",
      "受注管理：卸の月次依頼と X 社の週次発注ファイル取込",
      "全工程の生産計画（手動立案、システムは突合と可視化）",
      "工程実績（加工数・段取時間）の現場入力と進捗表示",
      "製品在庫の更新、出荷指示（納品指定日 / 7 日納期）、納品実績",
    ],
    releaseStrategy: [
      "時間固定・スコープ調整。削る順は出荷指示 → 在庫自動更新 → 週次発注取込。受注・計画・実績は削らない",
      "受け入れ基準はシナリオ 1 を一周できること。移行期間は Excel 併用を許容",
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
