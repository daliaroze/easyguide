import { useLocation, useNavigate, useParams } from 'react-router-dom'
import { useEffect, useState } from 'react'
import { getGuide } from '../api/guidesApi.js'
import { getGuideSteps } from '../api/stepsApi.js'
import './GuideReaderPage.css'
import easyGuideLogo from '../assets/easyguide-logo.png'

function GuideReaderPage() {
    const { guideId } = useParams()
    const navigate = useNavigate()
    const location = useLocation()
    const [guide, setGuide] = useState(null)
    const [steps, setSteps] = useState([])
    const [isLoading, setIsLoading] = useState(true)
    const [error, setError] = useState(null)
    const [currentStepIndex, setCurrentStepIndex] = useState(0)

    const returnTo = location.state?.returnTo
    const allowedReturnPaths = [
        '/dashboard',
        `/guides/${guideId}/edit`
    ]

    const safeReturnTo = allowedReturnPaths.includes(returnTo)
        ? returnTo
        : '/dashboard'

    const backLabel = safeReturnTo === '/dashboard'
        ? 'חזרה למדריכים שלי'
        : 'חזרה לעריכת המדריך'

    useEffect(() => {
        let isActive = true

        async function loadReaderData() {
            setIsLoading(true)
            setError(null)

            try {
                const [guideData, stepsData] = await Promise.all([
                    getGuide(guideId),
                    getGuideSteps(guideId)
                ])

                if (!isActive) return

                setGuide(guideData)
                setSteps(stepsData)
                setCurrentStepIndex(0)
            } catch (err) {
                if (isActive) {
                    setError('לא הצלחנו לטעון את המדריך. נסו שוב.')
                }
            } finally {
                if (isActive) {
                    setIsLoading(false)
                }
            }
        }

        loadReaderData()

        return () => {
            isActive = false
        }
    }, [guideId])

    return (
        <main className="guide-reader-page" dir="rtl">
            <div className="guide-reader-container">
                <div className="guide-reader-topbar">
                    <button
                        type="button"
                        className="guide-reader-back"
                        onClick={() => navigate(safeReturnTo)}
                    >
                        → {backLabel}
                    </button>

                    <img
                        src={easyGuideLogo}
                        alt="EasyGuide"
                        className="guide-reader-logo"
                    />
                </div>

                {isLoading ? (
                    <p>טוענת מדריך...</p>
                ) : error ? (
                    <p role="alert">{error}</p>
                ) : (
                    <>
                        <header className="guide-reader-header">
                            <h1>{guide.title}</h1>
                            {guide.description && <p>{guide.description}</p>}
                        </header>

                        {steps.length === 0 ? (
                            <p>עדיין אין שלבים במדריך הזה.</p>
                        ) : (
                            <section
                                className="guide-reader-step"
                                aria-label="קריאת שלבי המדריך"
                            >
                                <p className="guide-reader-progress">
                                    שלב {currentStepIndex + 1} מתוך {steps.length}
                                </p>

                                <h2>{steps[currentStepIndex].title}</h2>

                                {steps[currentStepIndex].description && (
                                    <p className="guide-reader-description">
                                        {steps[currentStepIndex].description}
                                    </p>
                                )}

                                <div className="guide-reader-actions">
                                    <button
                                        type="button"
                                        className="guide-reader-previous btn-secondary"
                                        disabled={currentStepIndex === 0}
                                        onClick={() =>
                                            setCurrentStepIndex(currentStepIndex - 1)
                                        }
                                    >
                                        הקודם
                                    </button>

                                    <button
                                        type="button"
                                        className="guide-reader-next btn-primary"
                                        disabled={
                                            currentStepIndex === steps.length - 1
                                        }
                                        onClick={() =>
                                            setCurrentStepIndex(currentStepIndex + 1)
                                        }
                                    >
                                        הבא
                                    </button>
                                </div>
                            </section>
                        )}
                    </>
                )}
            </div>
        </main>
    )
}

export default GuideReaderPage