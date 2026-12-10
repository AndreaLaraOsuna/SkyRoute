let reservaSeleccionadaId = null;

document.addEventListener("DOMContentLoaded", () => {
    if (!requerirAuth()) return;
    renderizarLayout("reservas", "inicio.html");

    cargarReservaciones();

    // Botones de cada tarjeta (delegación: la lista se vuelve a pintar después de cada cambio)
    document.getElementById("lista-reservas").addEventListener("click", (e) => {
        const boton = e.target.closest("[data-accion]");
        if (!boton) return;
        const id = Number(boton.dataset.id);
        if (boton.dataset.accion === "checkin") abrirModalCheckIn(id, boton.dataset.folio);
        if (boton.dataset.accion === "cancelar") abrirModalCancelar(id, boton.dataset.folio);
    });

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
            mostrarAviso({
                titulo: "Check-in realizado",
                mensaje: "Tu reservación quedó CONFIRMADA. A partir de ahora ya no se puede cancelar.",
                tipo: "exito"
            });
        } catch (error) {
            cerrarModal("modal-checkin");
            mostrarError(error.message, "No se pudo hacer el check-in");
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
            mostrarAviso({
                titulo: "Reservación cancelada",
                mensaje: "Tu reservación fue cancelada y los asientos quedaron libres.",
                tipo: "exito"
            });
        } catch (error) {
            cerrarModal("modal-cancelar-reserva");
            mostrarError(error.message, "No se pudo cancelar");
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
            const codigoOrigen = vuelo.codigoOrigen || "---";
            const codigoDestino = vuelo.codigoDestino || "---";
            const fechaTexto = vuelo.fecha ? formatearFechaReserva(vuelo.fecha) : "";
            const totalTexto = "$" + Number(res.total || 0).toLocaleString("es-MX", {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }) + " MXN";

            const clasesEstado = {
                PENDIENTE: "estado-pendiente",
                CONFIRMADA: "estado-confirmada",   // ya hizo check-in
                COMPLETADA: "estado-completada",
                CANCELADA: "estado-cancelada"
            };
            const claseEstado = clasesEstado[res.estado] || "estado-pendiente";

            const asientosHTML = (res.pasajeros || [])
                .map(p => `<p class="reserva-detalle">Asiento ${escaparHtml(p.asiento)}</p>`)
                .join("");

            const detallesPasajerosHTML = (res.pasajeros || [])
                .map(p => `<p class="reserva-detalle">${escaparHtml(p.nombreCompleto)} - Asiento ${escaparHtml(p.asiento)}</p>`)
                .join("");

            // El servidor decide qué acciones aplican (ventana de check-in de 3 días,
            // solo se cancela antes de hacer check-in)
            let botonCheckIn = "";
            if (res.puedeHacerCheckIn) {
                botonCheckIn = `<button type="button" class="boton boton-secundario boton-mini"
                                        data-accion="checkin" data-id="${res.id}" data-folio="${res.folio}">Hacer Check-In</button>`;
            } else if (res.estado === "PENDIENTE" && res.aperturaCheckIn && new Date(res.aperturaCheckIn) > new Date()) {
                botonCheckIn = `<span class="reserva-detalle">Check-in desde el ${formatearFechaHoraReserva(res.aperturaCheckIn)}</span>`;
            }
            const botonCancelar = res.puedeCancelar
                ? `<button type="button" class="enlace-cancelar"
                           data-accion="cancelar" data-id="${res.id}" data-folio="${res.folio}">Cancelar</button>`
                : "";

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

                        ${botonCheckIn}
                        ${botonCancelar}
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

function formatearFechaHoraReserva(fechaHoraISO) {
    const [fecha, hora] = fechaHoraISO.split("T");
    return `${formatearFechaReserva(fecha)} a las ${(hora || "").substring(0, 5)}`;
}

function formatearFechaReserva(fechaISO) {
    const [anio, mes, dia] = fechaISO.split("-").map(Number);
    const meses = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"];
    return `${dia} ${meses[mes - 1]} ${anio}`;
}