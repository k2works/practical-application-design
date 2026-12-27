// 明細の行の追加と削除、合計の表示。仕訳の入力と訂正で使う。
import { isBlank, totals } from './entry-form.js';

const byId = (id) => document.getElementById(id);
export const lines = byId('lines');

export const fieldOf = (row, name) => row.querySelector(`[data-field=${name}]`);
export const readLine = (row) => Object.fromEntries(
  [...row.querySelectorAll('[data-field]')].map((field) => [field.dataset.field, field.value]));

export const showTotals = ({ debitTotal, creditTotal, difference }) => {
  const absolute = difference < 0 ? -difference : difference;
  byId('debitTotal').textContent = debitTotal.toLocaleString('ja-JP');
  byId('creditTotal').textContent = creditTotal.toLocaleString('ja-JP');
  byId('difference').textContent = absolute.toLocaleString('ja-JP');
  const note = byId('difference-note');
  note.hidden = absolute.toString() === '0';
  note.textContent = `差額あり（${difference < 0 ? '貸方' : '借方'}が多い）`;
};
export const refreshTotals = () => showTotals(totals([...lines.rows].map(readLine)));

const renumber = () => [...lines.rows].forEach((row, index) => {
  const name = `${index + 1} 行目`;
  row.querySelector('[data-number]').textContent = index + 1;
  row.querySelectorAll('[data-field]').forEach((field) => {
    field.setAttribute('aria-label', `${name}の${field.dataset.label}`);
  });
  row.querySelector('[data-remove]').setAttribute('aria-label', `${name}を削除`);
});

/** 科目に合わせて、製品の欄を開き、取引先が必須かを示す。判断はサーバーでも行う。 */
const applyAccount = (row) => {
  const account = fieldOf(row, 'accountCode').selectedOptions[0];
  const product = fieldOf(row, 'productCode');
  product.disabled = account?.dataset.product !== 'true';
  if (product.disabled) {
    product.value = '';
  }
  // 費用の行で製品を選ばなければ、製品別の損益では共通費になる。
  const expense = !product.disabled && account.dataset.revenue !== 'true';
  product.options[0].textContent = expense ? '指定しない（共通費）' : '指定しない';
  const partner = fieldOf(row, 'partnerCode');
  const required = account?.dataset.partner === 'true';
  partner.required = required;
  partner.options[0].textContent = required ? '選んでください' : '指定しない';
};

/** 製品に既定の税区分があれば、売上の行に入れる。利用者は選び直せる。 */
const applyProduct = (row) => {
  const tax = fieldOf(row, 'productCode').selectedOptions[0]?.dataset.tax;
  if (tax && fieldOf(row, 'accountCode').selectedOptions[0]?.dataset.revenue === 'true') {
    fieldOf(row, 'taxCode').value = tax;
  }
};

export const addLine = () => {
  lines.append(byId('line-template').content.cloneNode(true));
  renumber();
  return lines.lastElementChild;
};

const removeLine = (row) => {
  const next = row.nextElementSibling ?? row.previousElementSibling;
  row.remove();
  const target = next ?? addLine();
  renumber();
  refreshTotals();
  fieldOf(target, 'side').focus();
};

/** 空の行を消してから送る。サーバーが示す行の番号と、画面の行の番号をそろえるため。 */
export const removeBlankLines = () => {
  [...lines.rows].filter((row) => isBlank(readLine(row))).forEach((row) => row.remove());
  renumber();
};

lines.addEventListener('input', refreshTotals);
lines.addEventListener('change', (event) => {
  const row = event.target.closest('tr');
  if (event.target.dataset.field === 'accountCode') {
    applyAccount(row);
  } else if (event.target.dataset.field === 'productCode') {
    applyProduct(row);
  }
});
lines.addEventListener('click', (event) => {
  if (event.target.closest('[data-remove]')) {
    removeLine(event.target.closest('tr'));
  }
});
lines.addEventListener('keydown', (event) => {
  const row = event.target.closest('tr');
  if (event.key === 'Enter' && !event.isComposing
      && event.target.dataset.field === 'amount' && row === lines.lastElementChild) {
    event.preventDefault();
    fieldOf(addLine(), 'side').focus();
  }
});
/** 修正と複製では、元の明細を行に入れる。今は使えない科目などは選べないので、空になる。 */
const fill = (row, source) => {
  const missed = [];
  const set = (name) => {
    const field = fieldOf(row, name);
    // 値のない属性は、画面に出ない。
    const value = source[name] ?? '';
    field.value = value;
    if (field.value !== value) {
      field.value = '';
      missed.push(value);
    }
  };
  ['side', 'accountCode'].forEach(set);
  applyAccount(row);
  ['amount', 'taxCode', 'partnerCode', 'productCode'].forEach(set);
  return missed;
};

byId('add-line').addEventListener('click', () => fieldOf(addLine(), 'side').focus());

/** 元の明細を行に入れる。元がなければ、空の行を 1 つ出す。選べずに空にした値を返す。 */
export const fillSourceLines = () => {
  const missed = [...byId('source-lines').children].flatMap((item) => fill(addLine(), item.dataset));
  if (lines.rows.length === 0) {
    addLine();
  } else {
    refreshTotals();
  }
  return missed;
};
