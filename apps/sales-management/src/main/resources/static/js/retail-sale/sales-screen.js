// @ts-check
/** 店頭販売の画面。DOM を触るのはここだけ。金額と確定の可否は、サーバーの応答を表示する。 */
import { 行の金額 } from './amounts.js';
import { 下書きの保持 } from './draft-store.js';
import * as api from './sales-api.js';
import { 顧客の受け渡し } from './customer-handoff.js';

const 要素 = (/** @type {string} */ id) => /** @type {any} */ (document.getElementById(id));
const 円 = (/** @type {number} */ 額) => `${額.toLocaleString('ja-JP')} 円`;

const 画面 = 要素('retail-sale');
const 保持 = new 下書きの保持({
  storage: window.localStorage,
  利用者: 画面.dataset.user,
  営業日: 画面.dataset.businessDate,
});

// 顧客の画面で選んだ顧客があれば、入力中の明細を残したまま付ける。
const 渡された顧客 = 顧客の受け渡し.受け取る(window.sessionStorage);
if (渡された顧客) 保持.顧客を決める(渡された顧客);

let 選んだ商品 = null;
let 選んだ区分 = '';
let 検索中止 = new AbortController();
let 評価中止 = new AbortController();
let 確定中 = false;

function 要素を作る(tag, text) {
  const node = document.createElement(tag);
  node.textContent = text;
  return node;
}

function 案内する(文) {
  要素('message').textContent = 文;
}

/** 区分のボタンを押したときは、名称が空でも、よく売れる順に出す（「すべて」を含む）。 */
async function 検索する(区分を押した = false) {
  検索中止.abort();
  検索中止 = new AbortController();
  const signal = 検索中止.signal;
  const 名称 = 要素('search').value.trim();
  if (!名称 && !選んだ区分 && !区分を押した) {
    要素('candidates').replaceChildren();
    return;
  }
  try {
    const 商品一覧 = await api.商品を探す(名称, 選んだ区分, signal);
    案内する('');
    要素('candidates').replaceChildren(...商品一覧.map(候補の行));
  } catch (失敗) {
    if (!signal.aborted) 案内する('読み込めませんでした。もう一度入力してください');
  }
}

/** 区分のボタンは、押された 1 つだけが押された状態になる。 */
function 区分を選ぶ(区分) {
  選んだ区分 = 区分;
  for (const ボタン of document.querySelectorAll('.category')) {
    ボタン.setAttribute('aria-pressed', String((ボタン.dataset.category ?? '') === 区分));
  }
  検索する(true);
}

function 候補の行(商品) {
  const 税の表示 = { 外税: '税抜', 内税: '税込', 非課税: '非課税' }[商品.taxType];
  const 計量 = 商品.saleUnit === '計量売り';
  const button = 要素を作る('button', `${商品.name}　${円(商品.unitPrice)}（${税の表示}）／${計量 ? '100 g' : '個'}`);
  button.type = 'button';
  button.addEventListener('click', () => {
    選んだ商品 = 商品;
    要素('selected').textContent = 商品.name;
    要素('quantity-label').textContent = 計量 ? '重量（g）' : '個数';
    要素('quantity').value = 計量 ? '' : '1';
    要素('add').disabled = false;
  });
  const item = document.createElement('li');
  item.append(button);
  return item;
}

function 明細に加える() {
  const 数量 = Number(要素('quantity').value);
  const 計量 = 選んだ商品?.saleUnit === '計量売り';
  if (!選んだ商品 || 要素('quantity').value.trim() === '' || !Number.isInteger(数量) || 数量 < 1) {
    案内する(計量 ? '重量は 1 g 以上の整数で入力してください' : '個数は 1 以上の整数で入力してください');
    return;
  }
  保持.明細を加える({
    productCode: 選んだ商品.productCode, name: 選んだ商品.name, quantity: 数量, unit: 計量 ? 'g' : '個',
  });
  案内する('');
  入力欄を空にする();
  評価し直す();
}

/** 次の商品を続けて入力できるようにする。 */
function 入力欄を空にする() {
  検索中止.abort();
  選んだ商品 = null;
  要素('search').value = '';
  要素('candidates').replaceChildren();
  要素('selected').textContent = '';
  要素('quantity-label').textContent = '個数';
  要素('quantity').value = '1';
  要素('add').disabled = true;
}

/** 明細を描く。金額は評価の応答があるときだけ出す。 */
function 明細を描く(評価) {
  const 金額一覧 = 評価 && 行の金額(保持.下書き.lines, 評価.lines);
  const 行 = 保持.下書き.lines.map((明細, 位置) => {
    const tr = document.createElement('tr');
    const 金額 = 金額一覧 ? 金額一覧[位置] : undefined;
    const 削除 = 要素を作る('button', '削除');
    削除.type = 'button';
    削除.addEventListener('click', () => {
      保持.明細を削除する(位置);
      評価し直す();
    });
    const 操作 = document.createElement('td');
    削除.disabled = 保持.確認中;
    操作.append(削除);
    tr.append(
      要素を作る('td', 明細.name),
      要素を作る('td', `${明細.quantity} ${明細.unit ?? '個'}`),
      要素を作る('td', 金額 === undefined ? '計算中' : 金額 === null ? '販売できません' : 円(金額)),
      操作,
    );
    return tr;
  });
  要素('lines').replaceChildren(...行);
}

/** 確認中は、内容を変える操作を止めて、再送だけを出す。 */
function 状態を映す() {
  const 確認中 = 保持.確認中;
  const 顧客 = 保持.下書き.customer;
  要素('customer-name').textContent = 顧客 ? `顧客番号 ${顧客.number}` : '匿名';
  要素('customer-clear').hidden = !顧客;
  要素('customer-clear').disabled = 確認中;
  要素('payment').value = 保持.下書き.paymentMethod ?? '';
  要素('payment').disabled = 確認中;
  要素('pending').hidden = !確認中;
  要素('confirm').hidden = 確認中;
  要素('abort').disabled = 確認中;
  要素('search').disabled = 確認中;
  要素('add').disabled = 確認中 || !選んだ商品;
  for (const button of 要素('lines').querySelectorAll('button')) button.disabled = 確認中;
}

function 合計を出す(消費税, 合計) {
  要素('tax').textContent = 消費税;
  要素('total').textContent = 合計;
}

/** 送信中は、確定できたか分かるまで画面を操作できないようにする。 */
function 送信中を映す(送信中) {
  要素('sending').hidden = !送信中;
  要素('entry').inert = 送信中;
  要素('abort').disabled = 送信中 || 保持.確認中;
}

async function 評価し直す() {
  評価中止.abort();
  評価中止 = new AbortController();
  const signal = 評価中止.signal;
  要素('confirm').disabled = true;
  明細を描く();
  状態を映す();
  // 古い合計をお客様に伝えないように、結果が出るまで消しておく。
  合計を出す('計算中', '計算中');
  要素('retry').hidden = true;
  要素('reason').textContent = '';
  try {
    const 評価 = await api.評価する(保持.要求(), signal);
    明細を描く(評価);
    合計を出す(円(評価.tax), 円(評価.totalIncludingTax));
    要素('reason').textContent = 評価.reasons.join('、');
    要素('confirm').disabled = !評価.confirmable;
  } catch (失敗) {
    if (signal.aborted) return;
    合計を出す('—', '—');
    要素('reason').textContent = `金額を確認できません。${失敗.message}`;
    要素('retry').hidden = false;
  }
}

/** 確定と、結果を確かめる再送。どちらも同じ確定要求 ID で送る。 */
// @GuidedTour(rank = 10) 確定を押したところ。送る前に下書きを「確認中」にして端末に保存し、確定要求 ID を付けて API に送る。
async function 確定する() {
  if (確定中) return;
  確定中 = true;
  const 再送 = 保持.確認中;
  要素('confirm').disabled = true;
  要素('resend').disabled = true;
  案内する('');
  保持.送信する();
  送信中を映す(true);
  try {
    完了を表示する(await api.確定する(保持.要求()));
  } catch (失敗) {
    if (失敗.kind === 'recorded') {
      記録済みを表示する(失敗.saleNumber);
      return;
    }
    // 業務ルール違反は記録していないと分かる。ログイン切れは、初めての送信なら記録していない。
    if (失敗.kind === 'rule' || (失敗.kind === 'auth' && !再送)) 保持.未送信に戻す();
    if (失敗.kind !== 'unknown') 案内する(失敗.message);
    状態を映す();
    要素('confirm').disabled = 失敗.kind === 'rule';
  } finally {
    確定中 = false;
    要素('resend').disabled = false;
    送信中を映す(false);
    if (保持.確認中) 状態を映す();
  }
}

function 完了を表示する(販売) {
  const 顧客 = 保持.下書き.customer;
  保持.破棄する();
  案内する('');
  要素('sale-number').textContent = 販売.saleNumber;
  要素('sale-total').textContent = 円(販売.totalIncludingTax);
  要素('pending').hidden = true;
  要素('entry').hidden = true;
  提案への引き継ぎを映す(顧客, 販売.saleNumber);
  要素('completed').hidden = false;
}

/** 顧客がいる販売だけ、販売を引き継いで提案を記録できる。匿名の販売には出さない。 */
function 提案への引き継ぎを映す(顧客, 販売番号) {
  const 入口 = 要素('propose');
  入口.hidden = !顧客;
  if (顧客) {
    入口.href = `/proposals?customer=${encodeURIComponent(顧客.number)}&sale=${encodeURIComponent(販売番号)}`;
  }
}

/** 同じ確定要求が別の内容で記録済み。再送させず、記録した番号を示して下書きを終える。 */
function 記録済みを表示する(販売番号) {
  保持.破棄する();
  案内する(`この販売は、販売番号 ${販売番号} としてすでに記録されています。画面の内容とは違うため、記録した内容を確かめてから次の販売へ進んでください`);
  要素('pending').hidden = true;
  要素('entry').hidden = true;
  要素('recorded').hidden = false;
}

function 次の販売へ() {
  入力欄を空にする();
  案内する('');
  要素('recorded').hidden = true;
  要素('completed').hidden = true;
  要素('entry').hidden = false;
  評価し直す();
}

要素('customer-clear').addEventListener('click', () => {
  保持.顧客を決める(null);
  評価し直す();
});
要素('payment').addEventListener('change', () => {
  保持.支払手段を決める(要素('payment').value || null);
  評価し直す();
});
要素('resend').addEventListener('click', 確定する);
要素('retry').addEventListener('click', 評価し直す);
要素('search').addEventListener('input', () => 検索する());
for (const ボタン of document.querySelectorAll('.category')) {
  ボタン.addEventListener('click', () => 区分を選ぶ(ボタン.dataset.category ?? ''));
}
要素('add').addEventListener('click', 明細に加える);
要素('confirm').addEventListener('click', 確定する);
要素('next').addEventListener('click', 次の販売へ);
要素('next-after-recorded').addEventListener('click', 次の販売へ);
要素('abort').addEventListener('click', () => 要素('abort-dialog').showModal());
要素('abort-keep').addEventListener('click', () => 要素('abort-dialog').close());
要素('abort-discard').addEventListener('click', () => {
  要素('abort-dialog').close();
  保持.破棄する();
  次の販売へ();
});

評価し直す();
