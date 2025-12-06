import { useEffect, useState } from "react";
import { fetchInbox } from "../api/messagesApi";

export default function MessagesPage({ token }) {
    const [messages, setMessages] = useState([]);
    const [error, setError] = useState("");

    useEffect(() => {
        if (!token) return; // استني لحد ما التوكن يجهز

        fetchInbox(token)
            .then(setMessages)
            .catch(err => setError(err.message));
    }, [token]);

    return (
        <div>
            <h2>Inbox</h2>
            {error && <p style={{ color: "red" }}>{error}</p>}
            <ul>
                {messages.map(m => (
                    <li key={m.id}>{m.content}</li>
                ))}
            </ul>
        </div>
    );
}
