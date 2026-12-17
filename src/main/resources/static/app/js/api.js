export class ApiError extends Error {
    constructor(message, fieldErrors = {}) {
        super(message);
        this.name = 'ApiError';
        this.fieldErrors = fieldErrors;
    }
}

let auth = null;

export function configureAuth(value) {
    auth = value;
}

async function request(method, url, body, expectsJson = true) {
    const headers = { Accept: 'application/json' };
    const options = { method, headers, credentials: 'same-origin' };
    if (body !== undefined) {
        headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    if (auth && ['POST', 'PUT', 'DELETE'].includes(method)) {
        headers[auth.csrfHeaderName] = auth.csrfToken;
    }

    const response = await fetch(url, options);
    if (response.status === 401) {
        window.location.assign('/login');
        throw new ApiError('Votre session a expiré.');
    }
    if (response.status === 204) return null;

    let payload = null;
    if (expectsJson) {
        const text = await response.text();
        payload = text ? JSON.parse(text) : null;
    }
    if (!response.ok) {
        throw new ApiError(payload?.detail || 'Une erreur est survenue.', payload?.errors || {});
    }
    return payload;
}

export const api = {
    get: url => request('GET', url),
    post: (url, body, expectsJson = true) => request('POST', url, body, expectsJson),
    put: (url, body) => request('PUT', url, body),
    delete: url => request('DELETE', url),
    logout: async () => {
        await request('POST', '/logout', undefined, false);
        window.location.assign('/login?logout');
    }
};
