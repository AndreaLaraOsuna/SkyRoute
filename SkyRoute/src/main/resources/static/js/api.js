// La URL de la API sale de js/config.js; si no existe, se usa la local por defecto
const API_BASE = (window.SKYROUTE_CONFIG && window.SKYROUTE_CONFIG.apiBase) || "http://localhost:8080/api";

// MODO ADMIN: El admin reserva a nombre de un cliente
(function recibirSesionDeAdmin() {
    if (!window.location.hash.includes("adminToken=")) return;
    const datos = new URLSearchParams(window.location.hash.substring(1));
    localStorage.setItem("skyroute_token", datos.get("adminToken"));
    localStorage.setItem("skyroute_modo_admin", datos.get("cliente") || "cliente");
    sessionStorage.removeItem("skyroute_reserva_en_curso");
    history.replaceState(null, "", window.location.pathname + window.location.search);
})();

// Escapa texto antes de meterlo en innerHTML (un nombre con comillas o < > no rompe el HTML)
function escaparHtml(texto) {
    return String(texto ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

function getModoAdmin() {
    return localStorage.getItem("skyroute_modo_admin");
}

function salirModoAdmin() {
    localStorage.removeItem("skyroute_token");
    localStorage.removeItem("skyroute_modo_admin");
    sessionStorage.clear();
    window.location.href = "/admin/reservaciones";
}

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
    if (getModoAdmin()) {
        salirModoAdmin();
        return;
    }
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
        headers,
        // La API se autentica solo con el token JWT: no se mandan cookies.
        // Así las peticiones a /api nunca tocan (ni cambian) la sesión JSESSIONID del panel admin.
        credentials: "omit"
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