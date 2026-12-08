// La URL de la API sale de js/config.js; si no existe, se usa la local por defecto
const API_BASE = (window.SKYROUTE_CONFIG && window.SKYROUTE_CONFIG.apiBase) || "http://localhost:8080/api";

function getToken() {
    return localStorage.getItem("skyroute_token");
}

function getCorreoUsuario() {
    const token = getToken();
    if (!token) return null;
    try {
        const payload = JSON.parse(atob(token.split(".")[1]));
        return payload.sub || null;
    } catch {
        return null;
    }
}

function cerrarSesion() {
    localStorage.removeItem("skyroute_token");
    sessionStorage.clear();
    window.location.href = "index.html";
}

function requerirAuth() {
    if (!getToken()) {
        window.location.href = "index.html";
        return false;
    }
    return true;
}

async function apiFetch(endpoint, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    const token = getToken();
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const respuesta = await fetch(`${API_BASE}${endpoint}`, {
        ...options,
        headers
    });

    if (respuesta.status === 401 && token) {
        cerrarSesion();
        throw new Error("Sesión expirada. Inicia sesión nuevamente.");
    }

    const data = await respuesta.json().catch(() => null);

    if (!respuesta.ok) {
        const detalle = data?.detalles?.length ? ` (${data.detalles.join(", ")})` : "";
        throw new Error((data?.mensaje || "Error en la solicitud") + detalle);
    }

    return data;
}