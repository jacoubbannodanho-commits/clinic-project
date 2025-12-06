import { apiClient } from "./apiClient";

const BASE = apiClient.bases.patient + "/api";

export async function fetchPatients() {
    return apiClient.get(`${BASE}/patients`);
}
