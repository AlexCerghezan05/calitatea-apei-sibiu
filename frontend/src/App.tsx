import { useEffect, useState } from 'react'
import { logout, me, type Account } from './api'
import { Header } from './Header'
import { HomePage } from './HomePage'
import { IconSprite } from './Icons'
import { LoginPage } from './LoginPage'
import { saveTheme, savedTheme, type Theme } from './theme'

// Two screens: "/" (DS-cas-home) and "/login" (DS-cas-login). The server answers both
// paths with this app (SpaController), so a reload keeps the page.
export default function App() {
  const [path, setPath] = useState(location.pathname)
  const [account, setAccount] = useState<Account | null | undefined>(undefined)
  const [theme, setTheme] = useState<Theme>(savedTheme)

  useEffect(() => {
    const onPop = () => setPath(location.pathname)
    window.addEventListener('popstate', onPop)
    return () => window.removeEventListener('popstate', onPop)
  }, [])

  useEffect(() => {
    me().then(setAccount, () => setAccount(null))
  }, [])

  function navigate(to: string) {
    if (to !== location.pathname) history.pushState(null, '', to)
    setPath(to)
  }

  function toggleTheme() {
    const next = theme === 'dark' ? 'light' : 'dark'
    saveTheme(next)
    setTheme(next)
  }

  async function onLogout() {
    if (await logout()) setAccount(null)
  }

  const onLogin = path === '/login'
  return (
    <>
      <IconSprite />
      <Header
        account={onLogin ? undefined : account}
        brandIsHeading={!onLogin}
        theme={theme}
        onToggleTheme={toggleTheme}
        onNavigate={navigate}
        onLogout={onLogout}
      />
      {onLogin ? (
        <LoginPage
          onLoggedIn={(a) => {
            setAccount(a)
            navigate('/')
          }}
        />
      ) : (
        <HomePage />
      )}
    </>
  )
}
