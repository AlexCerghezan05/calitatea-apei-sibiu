// Theme (DESIGN.md → Theme): light by default, dark only by manual choice, never from the
// system setting. The choice is a display preference kept in localStorage, not a token.

export type Theme = 'light' | 'dark'

const KEY = 'cas-theme'

export function savedTheme(): Theme {
  try {
    return localStorage.getItem(KEY) === 'dark' ? 'dark' : 'light'
  } catch {
    return 'light'
  }
}

export function applyTheme(theme: Theme) {
  document.documentElement.dataset.theme = theme
}

export function saveTheme(theme: Theme) {
  applyTheme(theme)
  try {
    localStorage.setItem(KEY, theme)
  } catch {
    // Storage blocked: the theme still changes for this page.
  }
}
