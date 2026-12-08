export async function getGuideSteps(guideId) {
    const response = await fetch(`/api/guides/${guideId}/steps`)

    if (!response.ok) {
        throw new Error('Failed to load guide steps')
    }

    return response.json()
}

export async function createStep(guideId, title, description) {
    const response = await fetch(`/api/guides/${guideId}/steps`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            title: title,
            description: description
        })
    })

    if (!response.ok) {
        throw new Error('Failed to create step')
    }

    return response.json()
}

export async function updateStep(guideId, stepId, title, description) {
    const response = await fetch(
        `/api/guides/${guideId}/steps/${stepId}`,
        {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                title: title,
                description: description
            })
        }
    )

    if (!response.ok) {
        throw new Error('Failed to update step')
    }

    return response.json()
}

export async function reorderSteps(guideId, stepIds) {
    const response = await fetch(`/api/guides/${guideId}/steps/order`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            stepIds: stepIds
        })
    })

    if (!response.ok) {
        throw new Error('Failed to reorder steps')
    }

    return response.json()
}

export async function deleteStep(guideId, stepId) {
    const response = await fetch(
        `/api/guides/${guideId}/steps/${stepId}`,
        {
            method: 'DELETE'
        }
    )

    if (!response.ok) {
        throw new Error('Failed to delete step')
    }
}