// Modal de avisos reutilizable (reemplaza a alert()).
// Uso: await mostrarAviso({ titulo: "Error", mensaje: "...", tipo: "error" });
// tipo: "error" | "exito" | "info". La promesa se resuelve cuando el usuario cierra el modal.

const ICONOS_AVISO = {
    error: "imgs/iconos/alerta.svg",
    exito: "imgs/iconos/exito.svg",
    info: "imgs/iconos/info.svg"
};

function obtenerModalAviso() {
    let fondo = document.getElementById("modal-aviso");
    if (fondo) return fondo;

    fondo = document.createElement("div");
    fondo.id = "modal-aviso";
    fondo.className = "modal-fondo modal-fondo-difuminado";
    fondo.setAttribute("role", "alertdialog");
    fondo.setAttribute("aria-modal", "true");
    fondo.setAttribute("aria-labelledby", "modal-aviso-titulo");
    fondo.setAttribute("aria-describedby", "modal-aviso-mensaje");
    fondo.innerHTML = `
        <div class="modal modal-centrado">
            <img id="modal-aviso-icono" src="" alt="" class="modal-icono">
            <h2 id="modal-aviso-titulo" class="modal-titulo"></h2>
            <p id="modal-aviso-mensaje" class="modal-texto"></p>
            <button type="button" id="modal-aviso-boton" class="boton boton-secundario boton-grande boton-bloque">Aceptar</button>
        </div>
    `;
    document.body.appendChild(fondo);
    return fondo;
}

function mostrarAviso({ titulo, mensaje = "", tipo = "info", textoBoton = "Aceptar" }) {
    const fondo = obtenerModalAviso();
    const boton = fondo.querySelector("#modal-aviso-boton");

    fondo.querySelector("#modal-aviso-icono").src = ICONOS_AVISO[tipo] || ICONOS_AVISO.info;
    // textContent: el mensaje puede venir del servidor, nunca se interpreta como HTML
    fondo.querySelector("#modal-aviso-titulo").textContent = titulo;
    fondo.querySelector("#modal-aviso-mensaje").textContent = mensaje;
    boton.textContent = textoBoton;

    return new Promise((resolve) => {
        const cerrar = () => {
            fondo.classList.remove("visible");
            boton.removeEventListener("click", cerrar);
            fondo.removeEventListener("click", clicFuera);
            document.removeEventListener("keydown", teclaEscape);
            resolve();
        };
        const clicFuera = (e) => { if (e.target === fondo) cerrar(); };
        const teclaEscape = (e) => { if (e.key === "Escape") cerrar(); };

        boton.addEventListener("click", cerrar);
        fondo.addEventListener("click", clicFuera);
        document.addEventListener("keydown", teclaEscape);

        fondo.classList.add("visible");
        boton.focus();
    });
}

function mostrarError(mensaje, titulo = "Algo salió mal") {
    return mostrarAviso({ titulo, mensaje, tipo: "error" });
}
