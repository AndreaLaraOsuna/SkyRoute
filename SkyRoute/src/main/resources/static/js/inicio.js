document.addEventListener("DOMContentLoaded", async () => {
    renderizarLayout("inicio");

    const selectOrigen = document.getElementById("busqueda-origen");
    const selectDestino = document.getElementById("busqueda-destino");
    const contenedorPopulares = document.getElementById("lista-destinos");
    const inputFecha = document.getElementById("busqueda-ida");

    // No permitir buscar vuelos en fechas pasadas (fecha local del usuario, formato AAAA-MM-DD)
    inputFecha.min = new Date().toLocaleDateString("en-CA");

    try {
        const [origenes, destinos, populares] = await Promise.all([
            apiFetch("/rutas/origenes"),
            apiFetch("/rutas/destinos"),
            apiFetch("/rutas/destinos-populares")
        ]);

        origenes.forEach(ciudad => {
            selectOrigen.insertAdjacentHTML("beforeend", `<option value="${ciudad}">${ciudad}</option>`);
        });

        destinos.forEach(ciudad => {
            selectDestino.insertAdjacentHTML("beforeend", `<option value="${ciudad}">${ciudad}</option>`);
        });

        const clasesBase = ["destino-guadalajara", "destino-madrid", "destino-buenos-aires"];
        contenedorPopulares.innerHTML = populares.map((dest, index) => {
            const slug = dest.toLowerCase().replace(/\s+/g, "-");
            const claseBase = clasesBase[index] || "";
            return `
                <article class="tarjeta-destino ${claseBase} destino-${slug}">
                    <h2 class="tarjeta-destino-nombre">${dest}</h2>
                    <a href="vuelos.html?destino=${encodeURIComponent(dest)}" class="boton boton-secundario">Buscar vuelos</a>
                </article>
            `;
        }).join("");
    } catch (error) {
        console.error("Error cargando datos de inicio:", error.message);
        contenedorPopulares.innerHTML = "";
        mostrarError(
            "No pudimos cargar los orígenes, destinos y destinos populares. Revisa tu conexión e intenta de nuevo. (" + error.message + ")",
            "No se pudo cargar la información"
        );
    }

    document.getElementById("form-busqueda").addEventListener("submit", (e) => {
        e.preventDefault();
        const params = new URLSearchParams();
        if (selectOrigen.value) params.set("origen", selectOrigen.value);
        if (selectDestino.value) params.set("destino", selectDestino.value);

        const fechaIda = inputFecha.value;
        if (fechaIda && fechaIda < inputFecha.min) {
            mostrarError("Elige una fecha de hoy en adelante.", "Fecha no válida");
            return;
        }
        if (fechaIda) params.set("fechaIda", fechaIda);

        params.set("pasajeros", document.getElementById("busqueda-pasajeros").value);
        window.location.href = `vuelos.html?${params.toString()}`;
    });
});