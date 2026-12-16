// stepsApi.js
// Step requests. httpClient adds the CSRF token and turns errors into ApiError.

import { apiRequest } from './httpClient.js'

export function getGuideSteps(guideId) {
    return apiRequest(`/api/guides/${guideId}/steps`)
}

export function createStep(guideId, title, description) {
    return apiRequest(`/api/guides/${guideId}/steps`, {
        method: 'POST',
        body: { title, description },
    })
}

export function updateStep(guideId, stepId, title, description) {
    return apiRequest(`/api/guides/${guideId}/steps/${stepId}`, {
        method: 'PUT',
        body: { title, description },
    })
}

export function reorderSteps(guideId, stepIds) {
    return apiRequest(`/api/guides/${guideId}/steps/order`, {
        method: 'PUT',
        body: { stepIds },
    })
}

export async function deleteStep(guideId, stepId) {
    await apiRequest(`/api/guides/${guideId}/steps/${stepId}`, { method: 'DELETE' })
}