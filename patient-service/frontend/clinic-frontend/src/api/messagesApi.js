import { apiClient } from "./apiClient";

const BASE = apiClient.bases.message;

export async function fetchInbox() {
    return apiClient.get(`${BASE}/api/messages/my-inbox`);
}
