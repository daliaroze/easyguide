import './AuthPages.css'
import easyGuideLogo from '../assets/easyguide-logo.png'
import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth.js'
import { ApiError, NetworkError } from '../api/httpClient.js'

// Translates a failed login into a message the user can understand.
function errorMessage(error) {
    if (error instanceof NetworkError) {
        return 'אין חיבור לשרת. בדקו את החיבור ונסו שוב.'
    }
    // The server never says whether the email exists, and neither do we.
    if (error instanceof ApiError && (error.status === 401 || error.status === 400)) {
        return 'האימייל או הסיסמה אינם נכונים.'
    }
    return 'משהו השתבש. נסו שוב בעוד רגע.'
}

function LoginPage() {
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [isSaving, setIsSaving] = useState(false)
    const [error, setError] = useState(null)
    const { login } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()

    // A message passed from another screen, for example after registration.
    const justRegistered = location.state?.registered === true

    async function handleSubmit(event) {
        event.preventDefault()
        if (isSaving) {
            return
        }

        if (!email.trim() || !password) {
            setError('נא להזין אימייל וסיסמה.')
            return
        }

        setIsSaving(true)
        setError(null)
        try {
            await login(email.trim(), password)
            navigate('/dashboard', { replace: true })
        } catch (err) {
            setError(errorMessage(err))
            setIsSaving(false)
        }
    }

    return (
        <main className="auth-page" dir="rtl">
            <div className="auth-card">
                <div className="auth-brand">
                    <img src={easyGuideLogo} alt="EasyGuide" />
                </div>

                <h1>כניסה</h1>
                <p className="auth-subtitle">שמחים לראות אותך שוב</p>

                {justRegistered && !error && (
                    <p className="auth-success" role="status">
                        ההרשמה הצליחה! עכשיו אפשר להתחבר.
                    </p>
                )}

                {error && <p className="auth-error" role="alert">{error}</p>}

                <form className="auth-form" onSubmit={handleSubmit} noValidate>
                    <label htmlFor="login-email">אימייל</label>
                    <input
                        id="login-email"
                        type="email"
                        dir="ltr"
                        autoComplete="email"
                        value={email}
                        onChange={(event) => setEmail(event.target.value)}
                    />

                    <label htmlFor="login-password">סיסמה</label>
                    <input
                        id="login-password"
                        type="password"
                        autoComplete="current-password"
                        value={password}
                        onChange={(event) => setPassword(event.target.value)}
                    />

                    <button type="submit" className="btn-primary" disabled={isSaving}>
                        {isSaving ? 'נכנסים...' : 'כניסה'}
                    </button>
                </form>

                <p className="auth-switch">
                    עוד אין לך חשבון? <Link to="/register">הרשמה</Link>
                </p>
            </div>
        </main>
    )
}

export default LoginPage
