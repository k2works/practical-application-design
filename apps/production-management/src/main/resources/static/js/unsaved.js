// 保存していない入力があるまま、別のボタンを押したら確かめる。画面を読み直すと、その入力は消える。
const changed = new Set();
document.addEventListener('input', (event) => {
  if (event.target.form) {
    changed.add(event.target.form);
  }
});
document.addEventListener('submit', (event) => {
  const losing = [...changed].some((form) => form !== event.target);
  if (losing && !window.confirm('保存していない入力があります。このまま進むと消えます。進みますか？')) {
    event.preventDefault();
  }
});
