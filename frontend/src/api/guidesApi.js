export async function getMyGuides() {
    const response = await fetch('/api/guides')

    if (!response.ok) {
        throw new Error('Failed to load guides')
    }

    return response.json()
}

export async function createGuide(title, description) {
    const response = await fetch('/api/guides', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            title: title,
            description: description,
        }),
    })

    if (!response.ok) {
        throw new Error('Failed to create guide')
    }

    return response.json()
}

export async function getGuide(guideId) {
    const response = await fetch(`/api/guides/${guideId}`)

    if (!response.ok) {
        throw new Error('Failed to load guide')
    }

    return response.json()
}

export async function updateGuide(guideId, title, description) {
    const response = await fetch(`/api/guides/${guideId}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            title: title,
            description: description
        })
    })

    if (!response.ok) {
        throw new Error('Failed to update guide')
    }

    return response.json()
}

export async function deleteGuide(guideId) {
    const response = await fetch(`/api/guides/${guideId}`, {
        method: 'DELETE'
    })

    if (!response.ok) {
        throw new Error('Failed to delete guide')
    }
}