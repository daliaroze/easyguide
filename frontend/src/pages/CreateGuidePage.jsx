import './CreateGuidePage.css'
import easyGuideLogo from '../assets/easyguide-logo.png'
import { useState } from 'react'
import { createGuide } from '../api/guidesApi.js'
import { useNavigate } from 'react-router-dom'

function CreateGuidePage() {
    const [title, setTitle] = useState('')
    const [description, setDescription] = useState('')
    const [isSaving, setIsSaving] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()

    async function handleSubmit(event) {
        event.preventDefault()
        if (isSaving) {
            return
        }

        setIsSaving(true)
        setError(null)
        try {
            const guide = await createGuide(title.trim(), description.trim())
            navigate(`/guides/${guide.id}/edit`)
        } catch (err) {
            setError('לא הצלחנו לשמור את המדריך. נסו שוב.')
        } finally {
            setIsSaving(false)
        }
    }

    return (
        <main className="create-guide-page" dir="rtl">
            <div className="create-guide-brand">
                <img src={easyGuideLogo} alt="EasyGuide" />
            </div>
            <button
                type="button"
                className="back-to-dashboard"
                onClick={() => navigate('/dashboard')}
            >
                → חזרה למסך הבית
            </button>
            <header>
                <h1>יצירת מדריך חדש</h1>
                <p>נתחיל בפרטים הבסיסיים של המדריך שלך</p>
            </header>

            <form className="create-guide-form" onSubmit={handleSubmit}>
                <label htmlFor="guide-title">כותרת המדריך</label>
                <input
                    id="guide-title"
                    type="text"
                    placeholder="למשל: איך מתחברים ל-Wi-Fi"
                    value={title}
                    onChange={(event) => setTitle(event.target.value)}
                    required
                />

                <label htmlFor="guide-description">תיאור המדריך (לא חובה)</label>
                <textarea
                    id="guide-description"
                    placeholder="על מה המדריך ומה נלמד בו?"
                    rows="4"
                    value={description}
                    onChange={(event) => setDescription(event.target.value)}
                />

                <button
                    type="submit"
                    className="btn-primary"
                    disabled={isSaving}
                >
                    {isSaving ? 'שומר...' : 'שמירת המדריך'}
                </button>
                {error && <p role="alert">{error}</p>}

            </form>
        </main>
    )
}

export default CreateGuidePage