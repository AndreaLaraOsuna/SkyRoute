document.addEventListener("DOMContentLoaded", () => {
    if (!requerirAuth()) return;
    renderizarLayout("inicio");

    const raw = sessionStorage.getItem("skyroute_ultima_confirmada");
    if (raw) {
        const reservacion = JSON.parse(raw);
        if (reservacion?.folio) {
            const folioEl = document.getElementById("confirmada-folio");
            folioEl.textContent = `Folio: ${reservacion.folio}`;
            folioEl.style.display = "block";
        }
        sessionStorage.removeItem("skyroute_ultima_confirmada");
    }
});