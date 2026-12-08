let reservaSeleccionadaId = null;

document.addEventListener("DOMContentLoaded", () => {
    if (!requerirAuth()) return;
    renderizarLayout("reservas", "inicio.html");

    cargarReservaciones();

    // Confirmar Check-In con PATCH en /api/reservaciones/{id}/estado
    document.getElementById("form-checkin-reserva").addEventListener("submit", async (e) => {
        e.preventDefault();
        if (!reservaSeleccionadaId) return;

        const btn = document.getElementById("btn-confirmar-checkin");
        btn.disabled = true;
        try {
            await apiFetch(`/reservaciones/${reservaSeleccionadaId}/estado`, {
                method: "PATCH",
                body: JSON.stringify({ estado: "CONFIRMADA" })
            });
            cerrarModal("modal-checkin");
            await cargarReservaciones();
        } catch (error) {
            alert(error.message);
        } finally {
            btn.disabled = false;
        }
    });

    // Confirmar Cancelación con PATCH en /api/reservaciones/{id}/estado
    document.getElementById("form-cancelar-reserva").addEventListener("submit", async (e) => {
        e.preventDefault();
        if (!reservaSeleccionadaId) return;

        const btn = document.getElementById("btn-confirmar-cancelar");
        btn.disabled = true;
        try {
            await apiFetch(`/reservaciones/${reservaSeleccionadaId}/estado`, {
                method: "PATCH",
                body: JSON.stringify({ estado: "CANCELADA" })
            });
            cerrarModal("modal-cancelar-reserva");
            await cargarReservaciones();
        } catch (error) {
            alert(error.message);
        } finally {
            btn.disabled = false;
        }
    });
});

async function cargarReservaciones() {
    const listaEl = document.getElementById("lista-reservas");
    const vacioEl = document.getElementById("mensaje-vacio");

    try {
        const reservaciones = await apiFetch("/reservaciones");

        if (!reservaciones || reservaciones.length === 0) {
            listaEl.innerHTML = "";
            vacioEl.style.display = "block";
            return;
        }

        vacioEl.style.display = "none";
        listaEl.innerHTML = reservaciones.map(res => {
            const vuelo = res.vuelo || {};
            const horaSalida = (vuelo.horaSalida || "00:00").substring(0, 5);
            const duracionMin = vuelo.duracionMinutos || 0;
            const horaLlegada = calcularHoraLlegadaReserva(horaSalida, duracionMin);
            const codigoOrigen = (vuelo.origen || "---").substring(0, 3).toUpperCase();
            const codigoDestino = (vuelo.destino || "---").substring(0, 3).toUpperCase();
            const fechaTexto = vuelo.fecha ? formatearFechaReserva(vuelo.fecha) : "";
            const totalTexto = "$" + Number(res.total || 0).toLocaleString("es-MX", {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }) + " MXN";

            const claseEstado = (res.estado === "CONFIRMADA" || res.estado === "CHECKIN")
                ? "estado-confirmada"
                : (res.estado === "CANCELADA" ? "estado-cancelada" : "estado-pendiente");

            const asientosHTML = (res.pasajeros || [])
                .map(p => `<p class="reserva-detalle">Asiento ${p.asiento}</p>`)
                .join("");

            const detallesPasajerosHTML = (res.pasajeros || [])
                .map(p => `<p class="reserva-detalle">${p.nombreCompleto} - Asiento ${p.asiento}</p>`)
                .join("");

            const puedeGestionar = res.estado === "CONFIRMADA" || res.estado === "PENDIENTE";

            return `
                <article class="tarjeta-reserva">
                    <span class="reserva-id">Folio: ${res.folio}</span>
                    <span class="estado estado-cuadrado ${claseEstado}">${res.estado}</span>

                    <div class="reserva-vuelo">
                        <div class="vuelo-itinerario">
                            <div class="vuelo-punto">
                                <span class="vuelo-hora">${horaSalida}</span>
                                <span class="vuelo-codigo">${codigoOrigen}</span>
                                <span class="vuelo-ciudad">${vuelo.origen || ""}</span>
                            </div>
                            <div class="vuelo-duracion">
                                <span>${Math.floor(duracionMin / 60)} h</span>
                                <span class="vuelo-linea"></span>
                            </div>
                            <div class="vuelo-punto">
                                <span class="vuelo-hora">${horaLlegada}</span>
                                <span class="vuelo-codigo">${codigoDestino}</span>
                                <span class="vuelo-ciudad">${vuelo.destino || ""}</span>
                            </div>
                        </div>

                        <p class="reserva-detalle">${fechaTexto}</p>
                        ${asientosHTML}

                        <details class="reserva-desplegable">
                            <summary>Ver detalles</summary>
                            ${detallesPasajerosHTML}
                        </details>
                    </div>

                    <div class="vuelo-precio">
                        <span class="vuelo-monto">${totalTexto}</span>
                        <span class="vuelo-numero">Vuelo ${vuelo.codigoRuta || ""}</span>

                        ${puedeGestionar ? `
                            <button type="button" class="boton boton-secundario boton-mini"
                                    onclick="abrirModalCheckIn(${res.id}, '${res.folio}')">Hacer Check-In</button>
                            <button type="button" class="enlace-cancelar"
                                    onclick="abrirModalCancelar(${res.id}, '${res.folio}')">Cancelar</button>
                        ` : ""}
                    </div>
                </article>
            `;
        }).join("");
    } catch (error) {
        vacioEl.textContent = "Error al cargar tus reservaciones: " + error.message;
        vacioEl.style.display = "block";
    }
}

function abrirModalCheckIn(id, folio) {
    reservaSeleccionadaId = id;
    document.getElementById("titulo-modal-checkin").textContent =
        `¿Deseas hacer check-in de tu reservación ${folio}?`;
    abrirModal("modal-checkin");
}

function abrirModalCancelar(id, folio) {
    reservaSeleccionadaId = id;
    document.getElementById("titulo-modal-cancelar").textContent =
        `¿Deseas cancelar tu reservación ${folio}?`;
    abrirModal("modal-cancelar-reserva");
}

function calcularHoraLlegadaReserva(horaSalidaHHMM, duracionMinutos) {
    const [h, m] = horaSalidaHHMM.split(":").map(Number);
    const totalMin = (h * 60 + m + duracionMinutos) % (24 * 60);
    return `${String(Math.floor(totalMin / 60)).padStart(2, "0")}:${String(totalMin % 60).padStart(2, "0")}`;
}

function formatearFechaReserva(fechaISO) {
    const [anio, mes, dia] = fechaISO.split("-").map(Number);
    const meses = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"];
    return `${dia} ${meses[mes - 1]} ${anio}`;
}