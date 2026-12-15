import { useState, type FormEvent } from 'react'
import './LoginPage.css'
import { login, type Account } from './api'
import { Icon } from './Icons'

type Status =
  | { kind: 'idle' }
  | { kind: 'loading' }
  | { kind: 'invalid' }
  | { kind: 'limited'; minutes: number }
  | { kind: 'network' }

function minutesText(minutes: number) {
  return minutes === 1 ? 'minut' : 'minute'
}

// DS-cas-login: one error message at a time.
export function LoginPage({ onLoggedIn }: { onLoggedIn: (account: Account) => void }) {
  const [status, setStatus] = useState<Status>({ kind: 'idle' })

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setStatus({ kind: 'loading' })
    const result = await login(String(form.get('email')), String(form.get('parola')))
    switch (result.kind) {
      case 'ok':
        onLoggedIn(result.account)
        return
      case 'invalid':
        setStatus({ kind: 'invalid' })
        return
      case 'limited':
        setStatus({ kind: 'limited', minutes: Math.max(1, Math.ceil(result.retryAfterSeconds / 60)) })
        return
      case 'failed':
        setStatus({ kind: 'network' })
    }
  }

  const loading = status.kind === 'loading'
  const invalid = status.kind === 'invalid'
  return (
    <main className="login-main">
      <form className="login-card" onSubmit={submit}>
        <h1>Intră în cont</h1>

        {status.kind === 'invalid' && (
          <div className="message" role="alert">
            <Icon name="alert" size={20} />
            <p>Emailul sau parola nu sunt corecte. Verifică-le și încearcă din nou.</p>
          </div>
        )}
        {status.kind === 'limited' && (
          <div className="message" role="alert">
            <Icon name="clock" size={20} />
            <p>
              Prea multe încercări pentru acest cont. Încearcă din nou peste{' '}
              <span className="num">{status.minutes}</span> {minutesText(status.minutes)}.
            </p>
          </div>
        )}
        {status.kind === 'network' && (
          <div className="message" role="alert">
            <Icon name="alert" size={20} />
            <p>Nu am putut contacta serverul. Verifică conexiunea și încearcă din nou.</p>
          </div>
        )}

        <div className="field">
          <label htmlFor="email">Email</label>
          <input id="email" name="email" type="email" autoComplete="username" required aria-invalid={invalid} />
        </div>
        <div className="field">
          <label htmlFor="parola">Parolă</label>
          <input
            id="parola"
            name="parola"
            type="password"
            autoComplete="current-password"
            required
            aria-invalid={invalid}
          />
        </div>
        <button className="button button-primary" type="submit" disabled={loading}>
          {loading ? 'Se verifică…' : 'Intră în cont'}
        </button>
      </form>
    </main>
  )
}
