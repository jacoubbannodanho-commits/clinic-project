import { apiClient } from "./apiClient";

const BASE = apiClient.bases.encounter + "/api";

export async function fetchEncounters() {
    return apiClient.get(`${BASE}/encounters`);
}

export async function createEncounter(data) {
    return apiClient.post(`${BASE}/encounters`, data);
}

export async function createCondition(data) {
    return apiClient.post(`${BASE}/conditions`, data);
}
