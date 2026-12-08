import familyImage from '../assets/welcome-family.png'
import './WelcomePage.css'
function WelcomePage() {
    return (
        <main dir="rtl" className="welcome-page">
            <h1>ברוכים הבאים ל־EasyGuide!</h1>

            <img
                src={familyImage}
                alt="בני משפחה מחייכים ומשתמשים יחד בטלפון"
                className="welcome-image"
            />

            <p>מדריכים פשוטים וברורים, צעד אחר צעד.</p>

            <button type="button">בואו נתחיל</button>
        </main>
    )
}

export default WelcomePage