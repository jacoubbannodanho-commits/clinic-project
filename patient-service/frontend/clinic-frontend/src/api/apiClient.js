import keycloak from "./keycloak";


async function authFetch(method, url, body) {

    await keycloak.updateToken(5).catch(() => keycloak.login());
    const token = keycloak.token;

    const headers = {
        "Content-Type": "application/json"
    };

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const options = { method, headers };

    if (body) {
        options.body = JSON.stringify(body);
    }

    const resp = await fetch(url, options);

    if (resp.status === 401) {
        console.warn("401 → försöker få nytt token");

        await keycloak.updateToken(5).catch(() => keycloak.login());
        headers["Authorization"] = `Bearer ${keycloak.token}`;

        const retryResp = await fetch(url, { method, headers, body: options.body });
        if (!retryResp.ok) {
            throw new Error("API error (retry failed): " + retryResp.status);
        }

        return retryResp.json();
    }

    if (!resp.ok) {
        throw new Error("API error: " + resp.status);
    }

    return resp.json();
}

const BASE_PATIENT   = "http://host.docker.internal:30082";
const BASE_ENCOUNTER = "http://host.docker.internal:30083";
const BASE_MESSAGE   = "http://host.docker.internal:30084";

export const apiClient = {
    get: (url) => authFetch("GET", url),
    post: (url, body) => authFetch("POST", url, body),
    put: (url, body) => authFetch("PUT", url, body),
    del: (url) => authFetch("DELETE", url),

    bases: {
        patient: BASE_PATIENT,
        encounter: BASE_ENCOUNTER,
        message: BASE_MESSAGE
    }
};
