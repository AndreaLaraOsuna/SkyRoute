document.addEventListener("DOMContentLoaded", async () => {
    if (!requerirAuth()) return;
    renderizarLayout("inicio", "vuelos.html");

    const params = new URLSearchParams(window.location.search);
    const vueloId = params.get("vueloId");
    // Entre 1 y 4 pasajeros, igual que el buscador de inicio y la validación de la API
    const MAX_PASAJEROS = 4;
    const cantidadPasajeros = Math.min(MAX_PASAJEROS, Math.max(1, parseInt(params.get("pasajeros"), 10) || 1));

    if (!vueloId) {
        window.location.href = "inicio.html";
        return;
    }

    const subtituloEl = document.getElementById("reservar-subtitulo");
    const contenedorEl = document.getElementById("contenedor-pasajeros");

    try {
        // Cargar detalle del vuelo y perfil del cliente autenticado en paralelo
        const [vuelo, perfil] = await Promise.all([
            apiFetch(`/vuelos/${vueloId}`),
            apiFetch("/clientes/perfil")
        ]);

        subtituloEl.textContent = `Vuelo ${vuelo.codigoRuta} · ${vuelo.origen} - ${vuelo.destino}`;

        // Renderizar bloques de formulario según la cantidad de pasajeros
        let html = "";
        for (let i = 1; i <= cantidadPasajeros; i++) {
            const esPrimero = i === 1;
            html += `
                <section class="tarjeta bloque-formulario" data-pasajero-index="${i}">
                    ${cantidadPasajeros > 1 ? `<h3 style="margin-bottom: 1rem;">Pasajero ${i}</h3>` : ""}

                    <div class="grupo-campo">
                        <label class="etiqueta" for="pasajero-nombre-${i}">Nombre completo</label>
                        <input type="text" class="campo campo-azul input-nombre" id="pasajero-nombre-${i}"
                               value="${esPrimero ? escaparHtml(perfil.nombreCompleto) : ""}" required>
                    </div>

                    <div class="fila-campos">
                        <div class="grupo-campo">
                            <label class="etiqueta" for="pasajero-nacimiento-${i}">Fecha de nacimiento</label>
                            <input type="date" class="campo campo-azul input-nacimiento" id="pasajero-nacimiento-${i}" required>
                        </div>

                        <div class="grupo-campo">
                            <label class="etiqueta" for="pasajero-nacionalidad-${i}">Nacionalidad</label>
                            <input type="text" class="campo campo-azul input-nacionalidad" id="pasajero-nacionalidad-${i}"
                                   value="Mexicana" required>
                        </div>
                    </div>

                    ${esPrimero ? `
                        <div class="fila-campos">
                            <div class="grupo-campo">
                                <label class="etiqueta" for="pasajero-correo">Correo electrónico</label>
                                <input type="email" class="campo campo-azul" id="pasajero-correo"
                                       value="${escaparHtml(perfil.correo)}" readonly>
                            </div>
                            <div class="grupo-campo">
                                <label class="etiqueta" for="pasajero-telefono">Teléfono</label>
                                <input type="tel" class="campo campo-azul" id="pasajero-telefono"
                                       value="${escaparHtml(perfil.telefono)}" readonly>
                            </div>
                        </div>
                    ` : ""}
                </section>
            `;
        }
        contenedorEl.innerHTML = html;

        // Guardar estado en sessionStorage
        document.getElementById("form-pasajeros").addEventListener("submit", (e) => {
            e.preventDefault();

            const bloques = document.querySelectorAll("[data-pasajero-index]");
            const pasajeros = Array.from(bloques).map(bloque => ({
                nombreCompleto: bloque.querySelector(".input-nombre").value.trim(),
                fechaNacimiento: bloque.querySelector(".input-nacimiento").value,
                nacionalidad: bloque.querySelector(".input-nacionalidad").value.trim()
            }));

            const reservaEnCurso = {
                vuelo: vuelo,
                pasajeros: pasajeros
            };

            sessionStorage.setItem("skyroute_reserva_en_curso", JSON.stringify(reservaEnCurso));
            window.location.href = "asientos.html";
        });
    } catch (error) {
        subtituloEl.textContent = "No se pudieron cargar los datos del vuelo.";
        mostrarError(error.message, "No se pudieron cargar los datos");
    }
});