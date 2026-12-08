import './DashboardPage.css'
import { useEffect, useState } from 'react'
import { getMyGuides } from '../api/guidesApi.js'
import BottomNavigation from '../components/BottomNavigation.jsx'
import easyGuideLogo from '../assets/easyguide-logo.png'
import { useNavigate } from 'react-router-dom'

function DashboardPage() {
    const [guides, setGuides] = useState([])
    const [isLoading, setIsLoading] = useState(true)
    const [error, setError] = useState(null)
    const navigate = useNavigate()

    useEffect(() => {
        async function loadGuides() {
            try {
                const data = await getMyGuides()
                setGuides(data)
            } catch (err) {
                setError('לא הצלחנו לטעון את המדריכים')
            } finally {
                setIsLoading(false)
            }
        }

        loadGuides()
    }, [])

    return (
        <main className="dashboard-page" dir="rtl">
            <div className="dashboard-brand">
                <img src={easyGuideLogo} alt="EasyGuide" />
            </div>
            <header className="dashboard-header">
                <h1>שלום, ברוכה השבה! 👋</h1>
                <p>מה ניצור היום?</p>
            </header>

            <button
                className="create-guide-button"
                type="button"
                onClick={() => navigate('/guides/new')}
            >
                <span className="create-guide-icon">＋</span>
                <span>יצירת מדריך חדש</span>
            </button>

            <section className="dashboard-stats" aria-label="סטטיסטיקות">
                <div className="stat-card stat-guides">
                    <span className="stat-icon" aria-hidden="true">📖</span>
                    <span className="stat-label">מדריכים</span>
                    <span className="stat-value">
                    {isLoading || error ? '—' : guides.length}
                    </span>
                </div>

                <div className="stat-card stat-folders">
                    <span className="stat-icon" aria-hidden="true">📁</span>
                    <span className="stat-label">תיקיות</span>
                    <span className="stat-value">—</span>
                </div>

                <div className="stat-card stat-profiles">
                    <span className="stat-icon" aria-hidden="true">👥</span>
                    <span className="stat-label">פרופילים</span>
                    <span className="stat-value">—</span>
                </div>
            </section>

            <section className="dashboard-guides" aria-labelledby="my-guides-title">
                <div className="guides-heading">
                    <h2 id="my-guides-title">המדריכים שלי</h2>
                </div>

                {isLoading ? (
                    <p>טוענת מדריכים...</p>
                ) : error ? (
                    <p role="alert">{error}</p>
                ) : guides.length === 0 ? (
                    <div className="guides-empty">
                        <span aria-hidden="true">📖</span>
                        <p>המדריכים שלך יופיעו כאן</p>
                    </div>
                ) : (
                    <div className="guides-list">
                        {guides.map((guide) => (
                            <article className="guide-card" key={guide.id}>
                                <h3>
                                    <button
                                        type="button"
                                        className="guide-card-title-button"
                                        onClick={() =>
                                            navigate(`/guides/${guide.id}/read`, {
                                                state: { returnTo: '/dashboard' }
                                            })
                                        }
                                    >
                                        {guide.title}
                                    </button>
                                </h3>

                                {guide.description && <p>{guide.description}</p>}

                                <div className="guide-card-actions">
                                    <button
                                        type="button"
                                        className="guide-card-read"
                                        onClick={() =>
                                            navigate(`/guides/${guide.id}/read`, {
                                                state: { returnTo: '/dashboard' }
                                            })
                                        }
                                    >
                                        📖 קריאת המדריך
                                    </button>

                                    <button
                                        type="button"
                                        className="guide-card-edit"
                                        onClick={() =>
                                            navigate(`/guides/${guide.id}/edit`)
                                        }
                                    >
                                        ✎ עריכה
                                    </button>
                                </div>
                            </article>
                        ))}
                    </div>
                )}
            </section>

            <section className="dashboard-shortcuts" aria-label="גישה מהירה">
                <div className="shortcut-card">
                    <span className="shortcut-icon" aria-hidden="true">📁</span>
                    <div>
                        <h2>ספריית תיקיות</h2>
                        <p>ארגון המדריכים לפי נושאים</p>
                    </div>
                </div>

                <div className="shortcut-card">
                    <span className="shortcut-icon" aria-hidden="true">👥</span>
                    <div>
                        <h2>פרופילים</h2>
                        <p>ניהול הספריות של בני המשפחה</p>
                    </div>
                </div>
            </section>


            <BottomNavigation />
        </main>
    )
}

export default DashboardPage