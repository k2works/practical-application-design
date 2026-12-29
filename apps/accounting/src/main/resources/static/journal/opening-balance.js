// 期首残高の画面。合計と差額を示し、確認を挟んで確定する。
import { amountToSend, totals } from './entry-form.js';
import { registerOpeningBalance } from './journal-api.js';

const byId = (id) => document.getElementById(id);
const form = byId('opening');
const button = byId('register');
const result = byId('result');
const fields = [...form?.querySelectorAll('input[data-account]') ?? []];
/** この入力の番号。送り直しても同じ番号を使う。 */
const requestId = crypto.randomUUID();
let done = false;

const entered = () => fields.filter((field) => field.value.trim())
  .map((field) => ({ side: field.dataset.side, accountCode: field.dataset.account, amount: field.value }));

const showTotals = () => {
  const sum = totals(entered());
  byId('debit-total').value = sum.debitTotal.toLocaleString();
  byId('credit-total').value = sum.creditTotal.toLocaleString();
  byId('difference').value = sum.difference.toLocaleString();
};

const showError = (texts) => {
  const message = document.createElement('p');
  message.className = 'error';
  message.setAttribute('role', 'alert');
  message.textContent = texts.join(' ');
  result.replaceChildren(message);
};

const showRegistered = ({ id, journalNumber }) => {
  const message = document.createElement('p');
  message.textContent = `期首残高を確定しました。仕訳番号 ${journalNumber}。`;
  const link = document.createElement('a');
  link.href = `/journals/${id}`;
  link.textContent = '仕訳を見る';
  result.replaceChildren(message, link);
  button.hidden = true;
};

const register = async () => {
  if (!window.confirm('期首残高を確定します。確定した仕訳は、書き換えられません。よろしいですか。')) {
    return;
  }
  byId('inputs').disabled = true;
  button.disabled = true;
  result.replaceChildren();
  const lines = entered().map((line) => ({ ...line, amount: amountToSend(line.amount) }));
  const answer = await registerOpeningBalance({ requestId, lines });
  if (answer.kind === 'done') {
    done = true;
    showRegistered(answer.journal);
    return;
  }
  byId('inputs').disabled = false;
  button.disabled = false;
  if (answer.kind === 'unknown') {
    showError(['確定できたか確認できません。もう一度確定を押してください。同じ登録が 2 回になることはありません。']);
  } else if (answer.kind === 'login') {
    showError(['ログインの期限が切れました。別のタブでログインしてから、もう一度確定を押してください。']);
  } else {
    showError([...new Set([answer.problem.detail, ...(answer.problem.reasons ?? [])])]);
  }
};

if (form) {
  form.addEventListener('submit', (event) => event.preventDefault());
  form.addEventListener('input', showTotals);
  button.addEventListener('click', register);
  window.addEventListener('beforeunload', (event) => {
    if (!done && entered().length > 0) {
      event.preventDefault();
    }
  });
}
