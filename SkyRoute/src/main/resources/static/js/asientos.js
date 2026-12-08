document.addEventListener("DOMContentLoaded", async () => {
    if (!requerirAuth()) return;

    const reservaRaw = sessionStorage.getItem("skyroute_reserva_en_curso");
    if (!reservaRaw) {
        window.location.href = "inicio.html";
        return;
    }

    const reserva = JSON.parse(reservaRaw);
    const vuelo = reserva.vuelo;
    const maxAsientos = reserva.pasajeros.length;

    renderizarLayout("inicio", `reservar.html?vueloId=${vuelo.id}&pasajeros=${maxAsientos}`);

    document.getElementById("asientos-subtitulo").textContent =
        `Selecciona ${maxAsientos} ${maxAsientos > 1 ? "asientos" : "asiento"}`;

    const cuadriculaEl = document.getElementById("mapa-cuadricula");
    // 6 asientos por fila (A-F), código fila + letra (12A) como en las aerolíneas: misma regla que valida el backend
    const totalFilas = Math.max(1, Math.floor((vuelo.asientos || 0) / 6));

    try {
        const ocupados = await apiFetch(`/vuelos/${vuelo.id}/asientos-ocupados`);
        const setOcupados = new Set(ocupados || []);

        const crearAsientoHTML = (codigo) => {
            const ocupado = setOcupados.has(codigo);
            return `
                <label class="asiento ${ocupado ? "asiento-ocupado" : ""}">
                    <input type="checkbox" name="asiento" value="${codigo}" class="selector-oculto" ${ocupado ? "disabled" : ""}>
                    ${ocupado ? "x" : ""}
                </label>
            `;
        };

        let html = `
            <span class="etiqueta-salida">Salida</span>
            <span></span>
            <span class="etiqueta-salida">Salida</span>
            <span class="letra-asiento">A</span>
            <span class="letra-asiento">B</span>
            <span class="letra-asiento">C</span>
            <span></span>
            <span class="letra-asiento">D</span>
            <span class="letra-asiento">E</span>
            <span class="letra-asiento">F</span>
        `;

        // Fila 1
        ["A", "B", "C"].forEach(col => { html += crearAsientoHTML(`1${col}`); });
        html += `<span class="numero-fila">1</span>`;
        ["D", "E", "F"].forEach(col => { html += crearAsientoHTML(`1${col}`); });

        // Salida rápida
        html += `
            <span class="etiqueta-salida-rapida">Salida rápida</span>
            <span></span>
            <span class="etiqueta-salida-rapida">Salida rápida</span>
        `;

        // Filas 2 a N
        for (let fila = 2; fila <= totalFilas; fila++) {
            ["A", "B", "C"].forEach(col => { html += crearAsientoHTML(`${fila}${col}`); });
            html += `<span class="numero-fila">${fila}</span>`;
            ["D", "E", "F"].forEach(col => { html += crearAsientoHTML(`${fila}${col}`); });
        }

        cuadriculaEl.innerHTML = html;

        // Control de selección máxima
        const checkboxesAsientos = document.querySelectorAll('input[name="asiento"]');
        checkboxesAsientos.forEach(cb => {
            cb.addEventListener("change", function () {
                const seleccionados = Array.from(checkboxesAsientos).filter(item => item.checked);

                if (maxAsientos === 1 && this.checked) {
                    checkboxesAsientos.forEach(otro => {
                        if (otro !== this) otro.checked = false;
                    });
                } else if (seleccionados.length > maxAsientos) {
                    this.checked = false;
                    mostrarAviso({
                        titulo: "Límite de asientos",
                        mensaje: `Solo puedes seleccionar ${maxAsientos} asiento(s) para esta reservación.`,
                        tipo: "info"
                    });
                }
            });
        });

        document.getElementById("form-asientos").addEventListener("submit", (e) => {
            e.preventDefault();
            const seleccionados = Array.from(checkboxesAsientos)
                .filter(cb => cb.checked)
                .map(cb => cb.value);

            if (seleccionados.length !== maxAsientos) {
                mostrarAviso({
                    titulo: "Faltan asientos",
                    mensaje: `Selecciona ${maxAsientos} asiento(s) antes de continuar. Llevas ${seleccionados.length}.`,
                    tipo: "info"
                });
                return;
            }

            // Asignar cada asiento a su pasajero
            reserva.pasajeros.forEach((p, idx) => {
                p.asiento = seleccionados[idx];
            });
            reserva.asientos = seleccionados;

            sessionStorage.setItem("skyroute_reserva_en_curso", JSON.stringify(reserva));
            window.location.href = "pago.html";
        });
    } catch (error) {
        cuadriculaEl.innerHTML = `<p>Error al cargar el mapa de asientos: ${error.message}</p>`;
    }
});