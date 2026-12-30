// 戻すのに手間のかかる操作は、送る前に 1 回だけ確かめる。
document.querySelectorAll('form[data-confirm]').forEach((form) => {
  form.addEventListener('submit', (event) => {
    if (!window.confirm(form.dataset.confirm)) {
      event.preventDefault();
    }
  });
});

// 承認の前に確かめる財務諸表は、財務諸表の画面から読み込んで同じ画面に示す。
// 読み込めなければ、置いてあるリンクをそのまま使う。
document.querySelectorAll('[data-src]').forEach(async (place) => {
  const response = await fetch(place.dataset.src);
  const page = new DOMParser().parseFromString(await response.text(), 'text/html');
  const statement = page.querySelector('[data-statement]');
  if (response.ok && statement) {
    place.replaceChildren(statement);
  }
});
