document.addEventListener("DOMContentLoaded", async () => {
    if (!requerirAuth()) return;
    renderizarLayout("inicio", "asientos.html");

    const reservaRaw = sessionStorage.getItem("skyroute_reserva_en_curso");
    if (!reservaRaw) {
        window.location.href = "inicio.html";
        return;
    }

    const reserva = JSON.parse(reservaRaw);
    const vuelo = reserva.vuelo;
    const asientosTexto = (reserva.asientos || []).join(", ");

    document.getElementById("pago-subtitulo").textContent =
        `Vuelo ${vuelo.codigoRuta} (${vuelo.origen} - ${vuelo.destino}) · Asiento ${asientosTexto}`;

    // Calcular montos
    const subtotal = vuelo.tarifa * reserva.pasajeros.length;
    const impuestos = Math.round(subtotal * 0.16 * 100) / 100;
    const total = subtotal + impuestos;

    const formatearMXN = (valor) =>
        "$" + valor.toLocaleString("es-MX", { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + " MXN";

    document.getElementById("pago-subtotal").textContent = formatearMXN(subtotal);
    document.getElementById("pago-impuestos").textContent = formatearMXN(impuestos);
    document.getElementById("pago-total").textContent = formatearMXN(total);

    try {
        const perfil = await apiFetch("/clientes/perfil");
        document.getElementById("pago-titular").value = perfil.nombreCompleto || "";
    } catch {
        // Si falla el perfil el usuario puede escribir el titular manualmente
    }

    // Toggle visual del CVV
    document.querySelector(".toggle-cvv")?.addEventListener("click", () => {
        const cvvInput = document.getElementById("pago-cvv");
        cvvInput.type = cvvInput.type === "password" ? "text" : "password";
    });

    // Enviar reservación con POST en /api/reservaciones
    document.getElementById("form-pago").addEventListener("submit", async (e) => {
        e.preventDefault();
        const btn = document.getElementById("btn-confirmar-pago");
        btn.disabled = true;
        btn.textContent = "Procesando reservación...";

        try {
            const metodoPago = document.querySelector('input[name="metodoPago"]:checked')?.value || "TARJETA";

            const payload = {
                vueloId: vuelo.id,
                metodoPago: metodoPago,
                pasajeros: reserva.pasajeros
            };

            const creada = await apiFetch("/reservaciones", {
                method: "POST",
                body: JSON.stringify(payload)
            });

            // Limpiar flujo en curso y guardar el folio confirmado
            sessionStorage.removeItem("skyroute_reserva_en_curso");
            sessionStorage.setItem("skyroute_ultima_confirmada", JSON.stringify(creada));

            window.location.href = "reserva-confirmada.html";
        } catch (error) {
            alert("No se pudo confirmar la reservación: " + error.message);
            btn.disabled = false;
            btn.textContent = "Confirmar reservación";
        }
    });
});