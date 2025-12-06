// src/pages/SearchPage.jsx
import React, { useState } from "react";
import { searchPatients, searchDoctorDay } from "../api/searchApi";


export default function SearchPage({ token }) {
    const [name, setName] = useState("");
    const [ssn, setSsn] = useState("");
    const [conditionCode, setConditionCode] = useState("");
    const [results, setResults] = useState([]);
    const [error, setError] = useState("");

    // För läkare-dag-sök
    const [practitionerId, setPractitionerId] = useState("");
    const [date, setDate] = useState("");
    const [doctorDayResult, setDoctorDayResult] = useState(null);

    async function handlePatientSearch(e) {
        e.preventDefault();
        setError("");
        setResults([]);

        try {
            const data = await searchPatients(token, { name, ssn, conditionCode });
            setResults(data);
        } catch (err) {
            console.error(err);
            setError(err.message);
        }
    }

    async function handleDoctorDaySearch(e) {
        e.preventDefault();
        setError("");
        setDoctorDayResult(null);

        try {
            const data = await searchDoctorDay(token, Number(practitionerId), date);
            setDoctorDayResult(data);
        } catch (err) {
            console.error(err);
            setError(err.message);
        }
    }

    return (
        <div>
            <h2>Search (Quarkus)</h2>

            {error && (
                <div style={{ color: "red", marginBottom: 10 }}>
                    {error}
                </div>
            )}

            {/* --- Patient-sök --- */}
            <section style={{ marginBottom: 30 }}>
                <h3>Sök patienter</h3>
                <form onSubmit={handlePatientSearch} style={{ marginBottom: 10 }}>
                    <div style={{ marginBottom: 5 }}>
                        <label>
                            Name:{" "}
                            <input
                                value={name}
                                onChange={e => setName(e.target.value)}
                                placeholder="t.ex. Anna"
                            />
                        </label>
                    </div>

                    <div style={{ marginBottom: 5 }}>
                        <label>
                            SSN:{" "}
                            <input
                                value={ssn}
                                onChange={e => setSsn(e.target.value)}
                                placeholder="personnummer"
                            />
                        </label>
                    </div>

                    <div style={{ marginBottom: 5 }}>
                        <label>
                            Condition code:{" "}
                            <input
                                value={conditionCode}
                                onChange={e => setConditionCode(e.target.value)}
                                placeholder="t.ex. I10"
                            />
                        </label>
                    </div>

                    <button type="submit">Sök patienter</button>
                </form>

                <div>
                    {results.length === 0 && <div>Inga patientresultat ännu.</div>}
                    {results.map((r, idx) => (
                        <div
                            key={idx}
                            style={{
                                border: "1px solid #ccc",
                                padding: 10,
                                marginBottom: 10
                            }}
                        >
                            <strong>
                                {r.patient?.firstName} {r.patient?.lastName}
                            </strong>{" "}
                            (id: {r.patient?.id}, ssn: {r.patient?.ssn})
                            <div>
                                <em>Conditions:</em>
                                {(!r.conditions || r.conditions.length === 0) && (
                                    <span> inga diagnoser</span>
                                )}
                                <ul>
                                    {r.conditions?.map(c => (
                                        <li key={c.id}>
                                            {c.code} – {c.description || ""}
                                        </li>
                                    ))}
                                </ul>
                            </div>
                        </div>
                    ))}
                </div>
            </section>

            {/* --- Läkare-dag-sök --- */}
            <section>
                <h3>Sök via läkare + dag</h3>
                <form onSubmit={handleDoctorDaySearch} style={{ marginBottom: 10 }}>
                    <div style={{ marginBottom: 5 }}>
                        <label>
                            Practitioner id:{" "}
                            <input
                                type="number"
                                value={practitionerId}
                                onChange={e => setPractitionerId(e.target.value)}
                            />
                        </label>
                    </div>
                    <div style={{ marginBottom: 5 }}>
                        <label>
                            Datum:{" "}
                            <input
                                type="date"
                                value={date}
                                onChange={e => setDate(e.target.value)}
                            />
                        </label>
                    </div>
                    <button type="submit">Sök dag</button>
                </form>

                {doctorDayResult && (
                    <div style={{ border: "1px solid #ccc", padding: 10 }}>
                        <div>
                            Läkare:{" "}
                            <strong>
                                {doctorDayResult.practitioner?.firstName}{" "}
                                {doctorDayResult.practitioner?.lastName}
                            </strong>
                        </div>
                        <div>Datum: {doctorDayResult.date}</div>

                        <h4>Encounters den dagen:</h4>
                        {doctorDayResult.encounters?.length === 0 && (
                            <div>Inga encounters.</div>
                        )}
                        <ul>
                            {doctorDayResult.encounters?.map((e, i) => (
                                <li key={i}>
                                    Patient: {e.patient?.firstName} {e.patient?.lastName} (id:{" "}
                                    {e.patient?.id}) – encounter id: {e.encounter?.id}
                                </li>
                            ))}
                        </ul>
                    </div>
                )}
            </section>
        </div>
    );
}
