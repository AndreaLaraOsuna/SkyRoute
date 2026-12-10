document.addEventListener("DOMContentLoaded", async () => {
    renderizarLayout("inicio", "inicio.html");

    const params = new URLSearchParams(window.location.search);
    const origen = params.get("origen") || "";
    const destino = params.get("destino") || "";
    const fechaIda = params.get("fechaIda") || "";
    const pasajeros = parseInt(params.get("pasajeros") || "1", 10);

    const tituloEl = document.getElementById("vuelos-titulo");
    const fechaEl = document.getElementById("vuelos-fecha");
    const subtituloEl = document.getElementById("vuelos-subtitulo");
    const listaEl = document.getElementById("lista-vuelos");

    if (origen && destino) {
        tituloEl.textContent = `${origen} - ${destino}`;
    } else if (destino) {
        tituloEl.textContent = `Vuelos a ${destino}`;
    }

    if (fechaIda) {
        fechaEl.textContent = formatearFechaCorta(fechaIda);
        fechaEl.style.display = "block";
    }

    // Construir query para el GET
    const query = new URLSearchParams();
    if (origen) query.set("origen", origen);
    if (destino) query.set("destino", destino);
    if (fechaIda) query.set("fecha", fechaIda);

    try {
        const vuelos = await apiFetch(`/vuelos${query.toString() ? "?" + query.toString() : ""}`);

        if (!vuelos || vuelos.length === 0) {
            subtituloEl.textContent = "No hay vuelos disponibles para los criterios seleccionados.";
            listaEl.innerHTML = "";
            return;
        }

        subtituloEl.textContent = "Selecciona el vuelo que mejor se adapte a tu viaje";
        listaEl.innerHTML = vuelos.map(vuelo => {
            const horaSalida = vuelo.horaSalida.substring(0, 5);
            const horaLlegada = calcularHoraLlegada(horaSalida, vuelo.duracionMinutos);
            const duracionTexto = formatearDuracion(vuelo.duracionMinutos);
            // Códigos IATA reales que calcula la API (MEX, MTY, GDL...)
            const codigoOrigen = vuelo.codigoOrigen;
            const codigoDestino = vuelo.codigoDestino;
            const tarifaFormateada = Number(vuelo.tarifa).toLocaleString("es-MX", { maximumFractionDigits: 0 });

            return `
                <article class="tarjeta-vuelo">
                    <span class="logo-skyroute">
                        <img src="imgs/iconos/avion.svg" alt="" class="icono">SKYROUTE
                    </span>
                    <div class="vuelo-itinerario">
                        <div class="vuelo-punto">
                            <span class="vuelo-hora">${horaSalida}</span>
                            <span class="vuelo-codigo">${codigoOrigen}</span>
                            <span class="vuelo-ciudad">${escaparHtml(vuelo.origen)}</span>
                        </div>
                        <div class="vuelo-duracion">
                            <span>${duracionTexto}</span>
                            <span class="vuelo-linea"></span>
                        </div>
                        <div class="vuelo-punto">
                            <span class="vuelo-hora">${horaLlegada}</span>
                            <span class="vuelo-codigo">${codigoDestino}</span>
                            <span class="vuelo-ciudad">${escaparHtml(vuelo.destino)}</span>
                        </div>
                    </div>
                    <div class="vuelo-precio">
                        <span class="vuelo-monto">$${tarifaFormateada} MXN</span>
                        <a href="reservar.html?vueloId=${vuelo.id}&pasajeros=${pasajeros}"
                           class="boton boton-secundario boton-mini">Reservar</a>
                    </div>
                </article>
            `;
        }).join("");
    } catch (error) {
        subtituloEl.textContent = "No se pudieron cargar los vuelos.";
        mostrarError(error.message, "No se pudieron cargar los vuelos");
    }
});

function calcularHoraLlegada(horaSalidaHHMM, duracionMinutos) {
    const [h, m] = horaSalidaHHMM.split(":").map(Number);
    const totalMin = (h * 60 + m + duracionMinutos) % (24 * 60);
    const hh = String(Math.floor(totalMin / 60)).padStart(2, "0");
    const mm = String(totalMin % 60).padStart(2, "0");
    return `${hh}:${mm}`;
}

function formatearDuracion(minutos) {
    const h = Math.floor(minutos / 60);
    const m = minutos % 60;
    return `${h} h${m > 0 ? ` ${m} min` : ""}`;
}

function formatearFechaCorta(fechaISO) {
    const [anio, mes, dia] = fechaISO.split("-").map(Number);
    const meses = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"];
    return `${String(dia).padStart(2, "0")} ${meses[mes - 1]} ${anio}`;
}