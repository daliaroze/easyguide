import './AuthPages.css'
import easyGuideLogo from '../assets/easyguide-logo.png'
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register } from '../api/authApi.js'
import { ApiError, NetworkError } from '../api/httpClient.js'

const MIN_PASSWORD_LENGTH = 12
const MAX_PASSWORD_BYTES = 72

// Hebrew letters take 2 bytes each in UTF-8, so we count bytes, not characters.
function utf8Length(text) {
    return new TextEncoder().encode(text).length
}

// Checks the form before sending it. Returns an error message, or null if valid.
// The server checks everything again: this is only to help the user quickly.
function validate(name, email, password) {
    if (!name.trim()) {
        return 'נא להזין שם.'
    }
    if (!email.trim()) {
        return 'נא להזין כתובת אימייל.'
    }
    if (password.length < MIN_PASSWORD_LENGTH) {
        return `הסיסמה צריכה להכיל לפחות ${MIN_PASSWORD_LENGTH} תווים.`
    }
    if (utf8Length(password) > MAX_PASSWORD_BYTES) {
        return 'הסיסמה ארוכה מדי. נסו סיסמה קצרה יותר.'
    }
    return null
}

// Translates a failed request into a message the user can understand.
function errorMessage(error) {
    if (error instanceof NetworkError) {
        return 'אין חיבור לשרת. בדקו את החיבור ונסו שוב.'
    }
    if (error instanceof ApiError && error.status === 409) {
        return 'כתובת האימייל הזו כבר רשומה. אפשר להתחבר במקום להירשם.'
    }
    if (error instanceof ApiError && error.status === 400) {
        return 'חלק מהפרטים אינם תקינים. בדקו את השדות ונסו שוב.'
    }
    return 'משהו השתבש. נסו שוב בעוד רגע.'
}

function RegisterPage() {
    const [name, setName] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [isSaving, setIsSaving] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()

    async function handleSubmit(event) {
        event.preventDefault()
        if (isSaving) {
            return
        }

        const validationError = validate(name, email, password)
        if (validationError) {
            setError(validationError)
            return
        }

        setIsSaving(true)
        setError(null)
        try {
            await register(name.trim(), email.trim(), password)
            // Registration does not log in. Send the user to Login with a message.
            navigate('/login', { state: { registered: true } })
        } catch (err) {
            setError(errorMessage(err))
        } finally {
            setIsSaving(false)
        }
    }

    return (
        <main className="auth-page" dir="rtl">
            <div className="auth-card">
                <div className="auth-brand">
                    <img src={easyGuideLogo} alt="EasyGuide" />
                </div>

                <h1>הרשמה</h1>
                <p className="auth-subtitle">יוצרים חשבון ומתחילים לכתוב מדריכים</p>

                {error && <p className="auth-error" role="alert">{error}</p>}

                <form className="auth-form" onSubmit={handleSubmit} noValidate>
                    <label htmlFor="register-name">שם</label>
                    <input
                        id="register-name"
                        type="text"
                        autoComplete="name"
                        value={name}
                        onChange={(event) => setName(event.target.value)}
                    />

                    <label htmlFor="register-email">אימייל</label>
                    <input
                        id="register-email"
                        type="email"
                        dir="ltr"
                        autoComplete="email"
                        value={email}
                        onChange={(event) => setEmail(event.target.value)}
                    />

                    <label htmlFor="register-password">סיסמה</label>
                    <input
                        id="register-password"
                        type="password"
                        autoComplete="new-password"
                        value={password}
                        onChange={(event) => setPassword(event.target.value)}
                    />
                    <p className="auth-hint">לפחות 12 תווים. אפשר להשתמש בעברית, באנגלית וברווחים.</p>

                    <button type="submit" className="btn-primary" disabled={isSaving}>
                        {isSaving ? 'נרשמים...' : 'הרשמה'}
                    </button>
                </form>

                <p className="auth-switch">
                    כבר יש לך חשבון? <Link to="/login">כניסה</Link>
                </p>
            </div>
        </main>
    )
}

export default RegisterPage
