// httpClient.js
// The one place in the frontend that talks to the backend.
// Every API file (auth, guides, steps) sends its requests through apiRequest.

const SAFE_METHODS = ['GET', 'HEAD', 'OPTIONS']

// The CSRF token lives only in memory (a module variable).
// It disappears when the page reloads, and we simply ask for a new one.
let csrfToken = null

// The server could not be reached at all (server down, no internet).
export class NetworkError extends Error {
    constructor() {
        super('Cannot reach the server')
        this.name = 'NetworkError'
    }
}

// The server answered, but with an error status (400, 401, 404, 409, 500...).
export class ApiError extends Error {
    constructor(status, body) {
        super(body?.message ?? `Request failed with status ${status}`)
        this.name = 'ApiError'
        this.status = status
        this.code = body?.code
        this.body = body
    }
}

async function send(url, options) {
    try {
        return await fetch(url, options)
    } catch {
        throw new NetworkError()
    }
}

async function readBody(response) {
    const text = await response.text()

    if (!text) {
        return null
    }

    try {
        return JSON.parse(text)
    } catch {
        return null
    }
}

export async function loadCsrfToken() {
    const response = await send('/api/auth/csrf', { cache: 'no-store' })
    const data = await readBody(response)

    if (!response.ok) {
        throw new ApiError(response.status, data)
    }

    csrfToken = data.token
    return csrfToken
}

export function clearCsrfToken() {
    csrfToken = null
}

export async function apiRequest(url, { method = 'GET', body } = {}, isRetry = false) {
    const headers = {}
    const needsCsrf = !SAFE_METHODS.includes(method)

    if (body !== undefined) {
        headers['Content-Type'] = 'application/json'
    }

    if (needsCsrf) {
        if (csrfToken === null) {
            await loadCsrfToken()
        }
        headers['X-CSRF-TOKEN'] = csrfToken
    }

    const response = await send(url, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    })

    // A 403 usually means our token is stale (for example, the Session expired
    // and the server started a new one). Get a fresh token and try once more.
    if (response.status === 403 && needsCsrf && !isRetry) {
        await loadCsrfToken()
        return apiRequest(url, { method, body }, true)
    }

    const data = await readBody(response)

    if (!response.ok) {
        throw new ApiError(response.status, data)
    }

    return data
}