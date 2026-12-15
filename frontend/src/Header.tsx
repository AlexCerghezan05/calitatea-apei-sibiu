import type { MouseEvent } from 'react'
import type { Account } from './api'
import { Icon } from './Icons'
import type { Theme } from './theme'

type Props = {
  /** undefined while /api/me is pending: neither account action is shown. */
  account?: Account | null
  /** DS-cas-home has the app name as its h1; DS-cas-login has its own h1. */
  brandIsHeading: boolean
  theme: Theme
  onToggleTheme: () => void
  onNavigate: (path: string) => void
  onLogout?: () => void
}

export function Header({ account, brandIsHeading, theme, onToggleTheme, onNavigate, onLogout }: Props) {
  const go = (path: string) => (event: MouseEvent) => {
    event.preventDefault()
    onNavigate(path)
  }
  const dark = theme === 'dark'
  return (
    <header className="header">
      <a className="brand" href="/" onClick={go('/')}>
        <Icon name="drop" size={24} />
        {brandIsHeading ? (
          <h1 className="brand-title">Calitatea apei · Sibiu</h1>
        ) : (
          <span>Calitatea apei · Sibiu</span>
        )}
      </a>
      <div className="header-actions">
        {account === null && (
          <a className="button button-secondary" href="/login" onClick={go('/login')}>
            Intră în cont
          </a>
        )}
        {account && (
          <div className="account">
            <span className="account-email" title={account.email}>
              {account.email}
            </span>
            <button className="button button-secondary" type="button" onClick={onLogout}>
              Ieși din cont
            </button>
          </div>
        )}
        <button
          className="icon-button"
          type="button"
          aria-label={dark ? 'Comută la tema luminoasă' : 'Comută la tema întunecată'}
          onClick={onToggleTheme}
        >
          <Icon name={dark ? 'sun' : 'moon'} size={24} />
        </button>
      </div>
    </header>
  )
}
