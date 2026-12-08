import { useEffect, useState } from 'react'
import { getGuide, updateGuide, deleteGuide } from '../api/guidesApi.js'
import {
    getGuideSteps,
    createStep,
    updateStep,
    reorderSteps,
    deleteStep
} from '../api/stepsApi.js'
import './EditGuidePage.css'
import { useNavigate, useParams } from 'react-router-dom'
import easyGuideLogo from '../assets/easyguide-logo.png'

function EditGuidePage() {
    const { guideId } = useParams()
    const navigate = useNavigate()

    const [guide, setGuide] = useState(null)
    const [isLoading, setIsLoading] = useState(true)
    const [error, setError] = useState(null)
    const [steps, setSteps] = useState([])
    const [stepTitle, setStepTitle] = useState('')
    const [stepDescription, setStepDescription] = useState('')
    const [isSavingStep, setIsSavingStep] = useState(false)
    const [stepError, setStepError] = useState(null)
    const [editingStepId, setEditingStepId] = useState(null)
    const [editTitle, setEditTitle] = useState('')
    const [editDescription, setEditDescription] = useState('')
    const [isUpdatingStep, setIsUpdatingStep] = useState(false)
    const [editError, setEditError] = useState(null)
    const [isReordering, setIsReordering] = useState(false)
    const [reorderError, setReorderError] = useState(null)
    const [isEditingGuide, setIsEditingGuide] = useState(false)
    const [guideTitle, setGuideTitle] = useState('')
    const [guideDescription, setGuideDescription] = useState('')
    const [isSavingGuide, setIsSavingGuide] = useState(false)
    const [guideEditError, setGuideEditError] = useState(null)

    useEffect(() => {
        async function loadGuide() {
            setIsLoading(true)
            setError(null)

            try {
                const [guideData, stepsData] = await Promise.all([
                    getGuide(guideId),
                    getGuideSteps(guideId)
                ])

                setGuide(guideData)
                setSteps(stepsData)
            } catch (err) {
                setError('לא הצלחנו לטעון את המדריך')
            } finally {
                setIsLoading(false)
            }
        }

        loadGuide()
    }, [guideId])

    async function handleAddStep(event) {
        event.preventDefault()

        if (isSavingStep) {
            return
        }

        setIsSavingStep(true)
        setStepError(null)

        try {
            await createStep(
                guideId,
                stepTitle.trim(),
                stepDescription.trim()
            )

            const updatedSteps = await getGuideSteps(guideId)
            setSteps(updatedSteps)

            setStepTitle('')
            setStepDescription('')
        } catch (err) {
            setStepError('לא הצלחנו לשמור את השלב. נסו שוב.')
        } finally {
            setIsSavingStep(false)
        }
    }
    function handleStartEdit(step) {
        setEditingStepId(step.id)
        setEditTitle(step.title)
        setEditDescription(step.description ?? '')
        setEditError(null)
    }

    function handleCancelEdit() {
        setEditingStepId(null)
        setEditError(null)
    }

    async function handleUpdateStep(event) {
        event.preventDefault()

        if (isUpdatingStep || editingStepId === null) {
            return
        }

        setIsUpdatingStep(true)
        setEditError(null)

        try {
            await updateStep(
                guideId,
                editingStepId,
                editTitle.trim(),
                editDescription.trim()
            )

            const updatedSteps = await getGuideSteps(guideId)
            setSteps(updatedSteps)
            setEditingStepId(null)
        } catch (err) {
            setEditError('לא הצלחנו לעדכן את השלב. נסו שוב.')
        } finally {
            setIsUpdatingStep(false)
        }
    }
    async function handleMoveStep(index, direction) {
        if (isReordering || isUpdatingStep || editingStepId !== null) {
            return
        }

        const targetIndex = index + direction

        if (targetIndex < 0 || targetIndex >= steps.length) {
            return
        }

        const reorderedSteps = [...steps]

        ;[reorderedSteps[index], reorderedSteps[targetIndex]] = [
            reorderedSteps[targetIndex],
            reorderedSteps[index]
        ]

        setIsReordering(true)
        setReorderError(null)

        try {
            const updatedSteps = await reorderSteps(
                guideId,
                reorderedSteps.map((step) => step.id)
            )

            setSteps(updatedSteps)
        } catch (err) {
            setReorderError('לא הצלחנו לשנות את סדר השלבים. נסי שוב.')
        } finally {
            setIsReordering(false)
        }
    }

    async function handleDeleteStep(step) {
        const confirmed = window.confirm(
            `האם למחוק? "${step.title}"?`
        )

        if (!confirmed) {
            return
        }

        setStepError(null)

        try {
            await deleteStep(guideId, step.id)

            const updatedSteps = await getGuideSteps(guideId)
            setSteps(updatedSteps)
        } catch (err) {
            setStepError('לא הצלחנו למחוק את השלב. נסו שוב.')
        }
    }
    function handleStartGuideEdit() {
        setGuideTitle(guide.title)
        setGuideDescription(guide.description ?? '')
        setIsEditingGuide(true)
    }
    async function handleSaveGuide(event) {
        event.preventDefault()

        if (isSavingGuide || !guideTitle.trim()) {
            return
        }

        setIsSavingGuide(true)
        setGuideEditError(null)

        try {
            const updatedGuide = await updateGuide(
                guideId,
                guideTitle.trim(),
                guideDescription.trim()
            )

            setGuide(updatedGuide)
            setIsEditingGuide(false)
        } catch (err) {
            setGuideEditError('לא הצלחנו לשמור את פרטי המדריך. נסו שוב.')
        } finally {
            setIsSavingGuide(false)
        }
    }

    async function handleDeleteGuide() {
        const confirmed = window.confirm(
            `האם אתם בטוחים שאתם למחוק את המדריך "${guide.title}" ואת כל השלבים שלו?`
        )

        if (!confirmed) {
            return
        }

        try {
            await deleteGuide(guideId)
            navigate('/dashboard')
        } catch (err) {
            setError('לא הצלחנו למחוק את המדריך. נסו שוב.')
        }
    }
    return (
        <main className="edit-guide-page" dir="rtl">
            <div className="edit-guide-brand">
                <button
                    type="button"
                    className="edit-guide-back"
                    onClick={() => navigate('/dashboard')}
                >
                    → חזרה למסך הבית
                </button>

                <img src={easyGuideLogo} alt="EasyGuide" />
            </div>
            <div className="edit-guide-container">
                {isLoading ? (
                    <p>טוענת מדריך...</p>
                ) : error ? (
                    <p role="alert" className="step-error">{error}</p>
                ) : (
                    <>
                        <header className="edit-guide-header">
                            {isEditingGuide ? (
                                <form className="guide-details-form" onSubmit={handleSaveGuide}>
                                    <label htmlFor="guide-title">שם המדריך</label>
                                    <input
                                        id="guide-title"
                                        type="text"
                                        value={guideTitle}
                                        onChange={(event) => setGuideTitle(event.target.value)}
                                        required
                                    />

                                    <label htmlFor="guide-description">תיאור המדריך</label>
                                    <textarea
                                        id="guide-description"
                                        value={guideDescription}
                                        onChange={(event) => setGuideDescription(event.target.value)}
                                        rows="3"
                                    />

                                    <button type="submit" disabled={isSavingGuide}>
                                        {isSavingGuide ? 'שומר...' : 'שמירת שינויים'}
                                    </button>

                                    <button
                                        type="button"
                                        onClick={() => setIsEditingGuide(false)}
                                    >
                                        ביטול
                                    </button>
                                    {guideEditError && (
                                        <p className="step-error" role="alert">
                                            {guideEditError}
                                        </p>
                                    )}
                                </form>
                            ) : (
                                <>
                                    <h1>{guide.title}</h1>
                                    {guide.description && <p>{guide.description}</p>}

                                    <button
                                        type="button"
                                        className="edit-guide-details-button"
                                        onClick={handleStartGuideEdit}
                                    >
                                        ✎ עריכת פרטי המדריך
                                    </button>

                                </>
                            )}
                            <button
                                type="button"
                                className="edit-guide-preview-button"
                                onClick={() => navigate(`/guides/${guideId}/read`, {
                                    state: {
                                        returnTo: `/guides/${guideId}/edit`
                                    }
                                })}
                            >
                                📖 תצוגה מקדימה
                            </button>
                        </header>

                        <section className="add-step-card" aria-labelledby="add-step-heading">
                            <h2 id="add-step-heading">הוספת שלב חדש</h2>

                            <form className="add-step-form" onSubmit={handleAddStep}>
                                <label htmlFor="step-title">כותרת השלב</label>
                                <input
                                    id="step-title"
                                    type="text"
                                    placeholder="למשל: פתיחת WhatsApp"
                                    value={stepTitle}
                                    onChange={(event) => setStepTitle(event.target.value)}
                                    required
                                />

                                <label htmlFor="step-description">תיאור השלב</label>
                                <textarea
                                    id="step-description"
                                    placeholder="מה צריך לעשות בשלב הזה?"
                                    value={stepDescription}
                                    onChange={(event) => setStepDescription(event.target.value)}
                                    rows="3"
                                />

                                <button
                                    className="add-step-button btn-primary"
                                    type="submit"
                                    disabled={isSavingStep}
                                >
                                    {isSavingStep ? 'שומרת שלב...' : '+ הוספת שלב'}
                                </button>

                                {stepError && (
                                    <p className="step-error" role="alert">{stepError}</p>
                                )}
                            </form>
                        </section>

                        <section className="steps-section" aria-labelledby="steps-heading">
                            <h2 id="steps-heading">שלבי המדריך ({steps.length})</h2>
                            {reorderError && (
                                <p className="step-error" role="alert">{reorderError}</p>
                            )}

                            {steps.length === 0 ? (
                                <p className="empty-steps">
                                    עדיין אין שלבים במדריך הזה. הוסיפו את השלב הראשון!
                                </p>
                            ) : (
                                <ol className="steps-list">
                                    {steps.map((step, index) => (
                                        <li className="step-card" key={step.id}>
                    <span className="step-number" aria-hidden="true">
                      {index + 1}
                    </span>

                                            <div className="step-content">
                                                {editingStepId === step.id ? (
                                                    <form className="step-edit-form" onSubmit={handleUpdateStep}>
                                                        <label htmlFor={`edit-title-${step.id}`}>כותרת השלב</label>
                                                        <input
                                                            id={`edit-title-${step.id}`}
                                                            type="text"
                                                            value={editTitle}
                                                            onChange={(event) => setEditTitle(event.target.value)}
                                                            required
                                                        />

                                                        <label htmlFor={`edit-description-${step.id}`}>תיאור השלב</label>
                                                        <textarea
                                                            id={`edit-description-${step.id}`}
                                                            value={editDescription}
                                                            onChange={(event) => setEditDescription(event.target.value)}
                                                            rows="3"
                                                        />

                                                        {editError && <p className="step-error" role="alert">{editError}</p>}

                                                        <div className="step-edit-actions">
                                                            <button type="submit" disabled={isUpdatingStep}>
                                                                {isUpdatingStep ? 'שומרת...' : 'שמירת שינויים'}
                                                            </button>

                                                            <button
                                                                type="button"
                                                                onClick={handleCancelEdit}
                                                                disabled={isUpdatingStep}
                                                            >
                                                                ביטול
                                                            </button>
                                                        </div>
                                                    </form>
                                                ) : (
                                                    <>
                                                        <h3>{step.title}</h3>
                                                        {step.description && <p>{step.description}</p>}

                                                        <button
                                                            type="button"
                                                            className="step-edit-button"
                                                            onClick={() => handleStartEdit(step)}
                                                        >
                                                            עריכה
                                                        </button>
                                                        <button
                                                            type="button"
                                                            className="step-delete-button"
                                                            onClick={() => handleDeleteStep(step)}
                                                        >
                                                            מחיקה
                                                        </button>
                                                    </>
                                                )}
                                            </div>
                                            <div className="step-order-actions">
                                                <button
                                                    type="button"
                                                    onClick={() => handleMoveStep(index, -1)}
                                                    disabled={index === 0 || isReordering || editingStepId !== null}
                                                    aria-label={`העלי את שלב ${index + 1}`}
                                                >
                                                    ↑
                                                </button>

                                                <button
                                                    type="button"
                                                    onClick={() => handleMoveStep(index, 1)}
                                                    disabled={
                                                        index === steps.length - 1 ||
                                                        isReordering ||
                                                        editingStepId !== null
                                                    }
                                                    aria-label={`הורידי את שלב ${index + 1}`}
                                                >
                                                    ↓
                                                </button>
                                            </div>
                                        </li>
                                    ))}
                                </ol>
                            )}
                        </section>
                        <button
                            type="button"
                            className="delete-guide-button"
                            onClick={handleDeleteGuide}
                        >
                            🗑 מחיקת מדריך
                        </button>
                    </>
                )}
            </div>
        </main>
    )
}

export default EditGuidePage