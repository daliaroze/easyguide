import './BottomNavigation.css'

function BottomNavigation() {
    return (
        <nav className="bottom-navigation" aria-label="ניווט ראשי">
            <div className="nav-item nav-item-active" aria-current="page">
                <span aria-hidden="true">🏠</span>
                <span>בית</span>
            </div>

            <div className="nav-item">
                <span aria-hidden="true">📖</span>
                <span>ספרייה</span>
            </div>

            <div className="nav-item">
                <span aria-hidden="true">👥</span>
                <span>פרופילים</span>
            </div>
        </nav>
    )
}

export default BottomNavigation