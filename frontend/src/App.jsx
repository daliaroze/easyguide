import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import EditGuidePage from './pages/EditGuidePage.jsx'
import DashboardPage from './pages/DashboardPage.jsx'
import CreateGuidePage from './pages/CreateGuidePage.jsx'
import GuideReaderPage from './pages/GuideReaderPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Navigate to="/dashboard" replace />} />
                <Route path="/dashboard" element={<DashboardPage />} />
                <Route path="/guides/new" element={<CreateGuidePage />} />
                <Route path="/guides/:guideId/edit" element={<EditGuidePage />} />
                <Route path="/guides/:guideId/read" element={<GuideReaderPage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />
            </Routes>
        </BrowserRouter>
    )
}

export default App