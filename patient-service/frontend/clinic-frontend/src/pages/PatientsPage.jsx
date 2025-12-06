import { useEffect, useState } from "react";
import { fetchPatients } from "../api/patientsApi";

export default function PatientsPage({ token }) {
    const [patients, setPatients] = useState([]);
    const [error, setError] = useState(null);

    useEffect(() => {
        fetchPatients(token)
            .then(setPatients)
            .catch(e => setError(e.message));
    }, [token]);

    return (
        <div>
            <h2>Patients</h2>
            {error && <p style={{ color: "red" }}>{error}</p>}
            <ul>
                {patients.map(p => (
                    <li key={p.id}>
                        {p.firstName} {p.lastName} – {p.ssn}
                    </li>
                ))}
            </ul>
        </div>
    );
}
