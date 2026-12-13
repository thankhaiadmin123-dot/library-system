import { useState } from 'react';
import { ACCENTS, applyTheme, loadTheme } from './theme.js';

export default function ThemeControls() {
  const [t, setT] = useState(loadTheme);
  const update = (patch) => {
    const next = { ...t, ...patch };
    setT(next);
    applyTheme(next);
  };
  return (
    <>
      <select className="mini" aria-label="Màu giao diện" data-testid="accent-select" value={t.accent}
              onChange={(e) => update({ accent: e.target.value })}>
        {Object.entries(ACCENTS).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
      </select>
      <button className="ghost small" data-testid="theme-toggle"
              onClick={() => update({ mode: t.mode === 'dark' ? 'light' : 'dark' })}>
        {t.mode === 'dark' ? 'Chế độ sáng' : 'Chế độ tối'}
      </button>
    </>
  );
}
