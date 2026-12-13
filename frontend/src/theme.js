const KEY = 'lib_theme';

export const ACCENTS = {
  teal: 'Xanh rừng',
  indigo: 'Xanh chàm',
  green: 'Xanh lá',
  plum: 'Tím mận'
};

export function loadTheme() {
  const base = {
    mode: 'light',
    accent: 'teal'
  };

  try {
    return {
      ...base,
      ...JSON.parse(localStorage.getItem(KEY))
    };
  } catch {
    return base;
  }
}

export function applyTheme(t) {
  document.documentElement.dataset.mode = t.mode;
  document.documentElement.dataset.accent = t.accent;

  try {
    localStorage.setItem(KEY, JSON.stringify(t));
  } catch {
    /* bỏ qua */
  }
}