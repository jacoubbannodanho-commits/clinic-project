import { apiClient } from "./apiClient";

const BASE = "http://localhost:30085/api";

export async function searchPatients({ name, ssn, conditionCode }) {
    const params = new URLSearchParams();

    if (name) params.append("name", name);
    if (ssn) params.append("ssn", ssn);
    if (conditionCode) params.append("conditionCode", conditionCode);

    const url = `${BASE}/search/patients?${params.toString()}`;
    return apiClient.get(url);
}

export async function searchDoctorDay(practitionerId, date) {
    if (!practitionerId || !date) {
        throw new Error("practitionerId och date krävs");
    }

    const url = `${BASE}/search/practitioners/${practitionerId}/day?date=${encodeURIComponent(date)}`;
    return apiClient.get(url);
}
