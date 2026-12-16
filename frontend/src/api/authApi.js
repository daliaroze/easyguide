// authApi.js
// The authentication requests: register, login, current user, logout.

import { apiRequest, clearCsrfToken } from './httpClient.js'

export function register(name, email, password) {
    return apiRequest('/api/auth/register', {
        method: 'POST',
        body: { name, email, password },
    })
}

export async function login(email, password) {
    const user = await apiRequest('/api/auth/login', {
        method: 'POST',
        body: { email, password },
    })

    // The server replaced the CSRF token during login.
    // Forget the old one; httpClient will fetch a fresh one when needed.
    clearCsrfToken()

    return user
}

export function getCurrentUser() {
    return apiRequest('/api/auth/me')
}

export async function logout() {
    try {
        await apiRequest('/api/auth/logout', { method: 'POST' })
    } finally {
        // The old Session is gone, so its token is useless too.
        clearCsrfToken()
    }
}