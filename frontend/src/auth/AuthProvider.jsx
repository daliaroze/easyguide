// AuthProvider.jsx
// Keeps "who is logged in" in one place, so every screen can ask for it.

import { useEffect, useState } from 'react'
import * as authApi from '../api/authApi.js'
import { ApiError } from '../api/httpClient.js'
import { AuthContext } from './useAuth.js'

// Asks the server "who am I?" and translates the answer into one of the states:
// 'authenticated'   - a manager is logged in (user holds her details)
// 'unauthenticated' - nobody is logged in
// 'error'           - the server could not be reached, so we do not know yet
// (The fourth state, 'loading', means we are still waiting for this answer.)
async function fetchAuthState() {
    try {
        const user = await authApi.getCurrentUser()
        return { status: 'authenticated', user }
    } catch (error) {
        // Only a 401 means "not logged in".
        // A network or server error must not log the manager out.
        if (error instanceof ApiError && error.status === 401) {
            return { status: 'unauthenticated', user: null }
        }
        return { status: 'error', user: null }
    }
}

export function AuthProvider({ children }) {
    const [auth, setAuth] = useState({ status: 'loading', user: null })

    // Runs once, when the application starts.
    useEffect(() => {
        fetchAuthState().then(setAuth)
    }, [])

    // Used by the "try again" button after a network error.
    function retry() {
        setAuth({ status: 'loading', user: null })
        fetchAuthState().then(setAuth)
    }

    async function login(email, password) {
        const user = await authApi.login(email, password)
        setAuth({ status: 'authenticated', user })
    }

    async function logout() {
        try {
            await authApi.logout()
        } finally {
            setAuth({ status: 'unauthenticated', user: null })
        }
    }

    // Called when a request returns 401 in the middle of work.
    function sessionExpired() {
        setAuth({ status: 'unauthenticated', user: null })
    }

    const value = {
        status: auth.status,
        user: auth.user,
        login,
        logout,
        retry,
        sessionExpired,
    }

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    )
}