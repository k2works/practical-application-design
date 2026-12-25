// 仕訳入力の画面。行の追加と削除、合計の表示、保存の結果の表示を行う。
import { amountToSend, isBlank, totals } from './entry-form.js';
import { saveDraft } from './journal-api.js';

const byId = (id) => document.getElementById(id);
const inputs = byId('inputs');
const entryDate = byId('entryDate');
const lines = byId('lines');
const saveButton = byId('save');
const nextButton = byId('next');
const result = byId('result');

/** この入力の番号。送り直しても同じ番号を使う。 */
const requestId = crypto.randomUUID();
/** 前に送った結果が分からない間は true。内容を変えずに送り直す。 */
let outcomeUnknown = false;

const fieldOf = (row, name) => row.querySelector(`[data-field=${name}]`);
const readLine = (row) => Object.fromEntries(
  [...row.querySelectorAll('[data-field]')].map((field) => [field.dataset.field, field.value]));

const showTotals = ({ debitTotal, creditTotal, difference }) => {
  const absolute = difference < 0 ? -difference : difference;
  byId('debitTotal').textContent = debitTotal.toLocaleString('ja-JP');
  byId('creditTotal').textContent = creditTotal.toLocaleString('ja-JP');
  byId('difference').textContent = absolute.toLocaleString('ja-JP');
  const note = byId('difference-note');
  note.hidden = absolute.toString() === '0';
  note.textContent = `差額あり（${difference < 0 ? '貸方' : '借方'}が多い）`;
};
const refreshTotals = () => showTotals(totals([...lines.rows].map(readLine)));

const renumber = () => [...lines.rows].forEach((row, index) => {
  const name = `${index + 1} 行目`;
  row.querySelector('[data-number]').textContent = index + 1;
  row.querySelectorAll('[data-field]').forEach((field) => {
    field.setAttribute('aria-label', `${name}の${field.dataset.label}`);
  });
  row.querySelector('[data-remove]').setAttribute('aria-label', `${name}を削除`);
});

const addLine = () => {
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
const removeBlankLines = () => {
  [...lines.rows].filter((row) => isBlank(readLine(row))).forEach((row) => row.remove());
  renumber();
};

const readDraft = () => ({
  requestId,
  entryDate: entryDate.value,
  type: '通常',
  description: byId('description').value,
  lines: [...lines.rows].map(readLine).map((line) => ({ ...line, amount: amountToSend(line.amount) })),
});

const clearError = () => {
  byId('entry-error')?.remove();
  document.querySelectorAll('[aria-invalid]').forEach((field) => {
    field.removeAttribute('aria-invalid');
    field.removeAttribute('aria-describedby');
  });
};

/** 理由を place の後ろに出し、直す欄があれば、そこへ移る。 */
const showError = (content, place, fields = []) => {
  const error = document.createElement('p');
  error.id = 'entry-error';
  error.className = 'error';
  error.setAttribute('role', 'alert');
  error.append(...content);
  place.after(error);
  fields.forEach((field) => {
    field.setAttribute('aria-invalid', 'true');
    field.setAttribute('aria-describedby', error.id);
  });
  fields[0]?.focus();
};

const showRejected = ({ code, detail, line }) => {
  const reason = [detail ?? '保存できませんでした。入力を確かめてください。'];
  if (code === 'ENTRY_DATE') {
    showError(reason, entryDate, [entryDate]);
  } else if (code === 'LINE') {
    const row = lines.rows[line - 1];
    showError(reason, fieldOf(row, 'side').closest('table'), [...row.querySelectorAll('[data-field]')]);
  } else {
    showError(reason, result);
  }
};

const loginMessage = () => {
  const link = document.createElement('a');
  link.href = '/login';
  link.target = '_blank';
  link.rel = 'noopener';
  link.textContent = '別のタブでログイン';
  return ['ログインの期限が切れました。入力は残っています。', link, 'してから、この画面でもう一度送ってください。'];
};

const showSaved = (draft) => {
  showTotals(draft);
  const saved = document.createElement('p');
  saved.textContent = '下書きを保存しました。まだ確定していないので、残高には入っていません。';
  const reasons = draft.confirmable ? ['この仕訳は確定できる状態です。'] : draft.reasons;
  result.replaceChildren(saved, ...reasons.map((reason) => {
    const item = document.createElement('p');
    item.textContent = reason;
    return item;
  }));
  saveButton.hidden = true;
  nextButton.hidden = false;
  nextButton.focus();
};

const save = async () => {
  clearError();
  if (!outcomeUnknown) {
    removeBlankLines();
  }
  const draft = readDraft();
  inputs.disabled = true;
  saveButton.disabled = true;
  const answer = await saveDraft(draft);
  saveButton.disabled = false;

  if (answer.kind === 'saved') {
    showSaved(answer.draft);
    return;
  }
  if (answer.kind !== 'login') {
    outcomeUnknown = answer.kind === 'unknown';
  }
  if (lines.rows.length === 0) {
    addLine();
  }
  inputs.disabled = outcomeUnknown;
  saveButton.textContent = outcomeUnknown ? 'もう一度送る' : '保存（下書き）';
  if (answer.kind === 'rejected') {
    showRejected(answer.problem);
  } else if (answer.kind === 'login') {
    showError(loginMessage(), result);
  } else {
    showError(['保存できたか確認できません。入力は残っています。「もう一度送る」を押して確かめてください。同じ仕訳が 2 件になることはありません。'], result);
    saveButton.focus();
  }
};

lines.addEventListener('input', refreshTotals);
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
// Enter を押しただけで保存しないようにする。
byId('entry').addEventListener('submit', (event) => event.preventDefault());
byId('add-line').addEventListener('click', () => fieldOf(addLine(), 'side').focus());
saveButton.addEventListener('click', save);
nextButton.addEventListener('click', () => location.assign('/journals/new'));

addLine();
