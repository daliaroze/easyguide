// guidesApi.js
// Guide requests. httpClient adds the CSRF token and turns errors into ApiError.

import { apiRequest } from './httpClient.js'

export function getMyGuides() {
    return apiRequest('/api/guides')
}

export function createGuide(title, description) {
    return apiRequest('/api/guides', {
        method: 'POST',
        body: { title, description },
    })
}

export function getGuide(guideId) {
    return apiRequest(`/api/guides/${guideId}`)
}

export function updateGuide(guideId, title, description) {
    return apiRequest(`/api/guides/${guideId}`, {
        method: 'PUT',
        body: { title, description },
    })
}

export async function deleteGuide(guideId) {
    await apiRequest(`/api/guides/${guideId}`, { method: 'DELETE' })
}