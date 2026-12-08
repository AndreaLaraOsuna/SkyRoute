document.addEventListener("DOMContentLoaded", async () => {
    if (!requerirAuth()) return;
    renderizarLayout("inicio");

    const tituloEl = document.getElementById("confirmada-titulo");
    const folioEl = document.getElementById("confirmada-folio");
    const datosEl = document.getElementById("confirmada-datos");
    const notaEl = document.getElementById("confirmada-nota");

    const id = new URLSearchParams(window.location.search).get("id");
    if (!id) {
        window.location.href = "mis-reservas.html";
        return;
    }

    try {
        // GET /api/reservaciones/{id}: la página funciona aunque se recargue o se abra después
        const reservacion = await apiFetch(`/reservaciones/${encodeURIComponent(id)}`);
        const vuelo = reservacion.vuelo || {};

        tituloEl.textContent = "Reserva confirmada";
        folioEl.textContent = `Folio: ${reservacion.folio}`;
        folioEl.style.display = "block";

        const filas = [
            ["Vuelo", `${vuelo.codigoRuta || ""} · ${vuelo.codigoOrigen || ""} → ${vuelo.codigoDestino || ""}`],
            ["Fecha", `${formatearFechaConfirmada(vuelo.fecha)} · ${(vuelo.horaSalida || "").substring(0, 5)}`],
            ["Pasajeros", (reservacion.pasajeros || [])
                .map(p => `${p.nombreCompleto} (${p.asiento})`).join(", ")],
            ["Total", "$" + Number(reservacion.total || 0).toLocaleString("es-MX", {
                minimumFractionDigits: 2, maximumFractionDigits: 2
            }) + " MXN"],
            ["Estado", reservacion.estado]
        ];

        // textContent en cada celda: los nombres los escribió el usuario
        datosEl.replaceChildren(...filas.flatMap(([etiqueta, valor]) => {
            const dt = document.createElement("strong");
            dt.textContent = etiqueta;
            const dd = document.createElement("span");
            dd.textContent = valor;
            return [dt, dd];
        }));
        datosEl.style.display = "grid";

        if (reservacion.aperturaCheckIn && reservacion.estado === "PENDIENTE") {
            notaEl.textContent = `Podrás hacer check-in desde Mis Reservas a partir del ${formatearFechaHora(reservacion.aperturaCheckIn)}.`;
            notaEl.style.display = "block";
        }
    } catch (error) {
        tituloEl.textContent = "No pudimos cargar tu reservación";
        folioEl.textContent = error.message;
        folioEl.style.display = "block";
    }
});

function formatearFechaConfirmada(fechaISO) {
    if (!fechaISO) return "";
    const [anio, mes, dia] = fechaISO.split("-").map(Number);
    const meses = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"];
    return `${dia} ${meses[mes - 1]} ${anio}`;
}

function formatearFechaHora(fechaHoraISO) {
    const [fecha, hora] = fechaHoraISO.split("T");
    return `${formatearFechaConfirmada(fecha)} a las ${(hora || "").substring(0, 5)}`;
}
