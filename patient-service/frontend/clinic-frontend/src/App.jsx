import { Link, Routes, Route } from "react-router-dom";
import PatientsPage from "./pages/PatientsPage.jsx";
import EncountersPage from "./pages/EncountersPage.jsx";
import MessagesPage from "./pages/MessagesPage.jsx";
import SearchPage from "./pages/SearchPage.jsx";
import { useEffect } from "react";

export default function App({ keycloak }) {
    const token = keycloak.token;

    useEffect(() => {
        const i = setInterval(() => {
            keycloak.updateToken(60).catch(() => keycloak.login());
        }, 20000);

        return () => clearInterval(i);
    }, [keycloak]);

    return (
        <div style={{ padding: "20px" }}>
            <h1>Clinic</h1>

            <div>
                Logged in as: {keycloak.tokenParsed?.preferred_username}
                <button
                    onClick={() => keycloak.logout()}
                    style={{ marginLeft: 10 }}
                >
                    Logout
                </button>
            </div>

            <nav style={{ marginBottom: 20 }}>
                <Link to="/patients" style={{ marginRight: 10 }}>Patients</Link>
                <Link to="/encounters" style={{ marginRight: 10 }}>Encounters</Link>
                <Link to="/messages" style={{ marginRight: 10 }}>Inbox</Link>
                <Link to="/search">Search</Link>
            </nav>

            <Routes>
                <Route path="/patients" element={<PatientsPage token={token} />} />
                <Route path="/encounters" element={<EncountersPage token={token} />} />
                <Route path="/messages" element={<MessagesPage token={token} />} />
                <Route path="/search" element={<SearchPage token={token} />} />
                <Route path="*" element={<div>Welcome</div>} />
            </Routes>
        </div>
    );
}
