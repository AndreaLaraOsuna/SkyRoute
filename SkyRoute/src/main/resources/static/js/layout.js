function renderizarLayout(paginaActiva, urlRegresar = null) {
    const correo = getCorreoUsuario() || "Invitado";
    const autenticado = Boolean(getToken());

    const headerEl = document.getElementById("app-header");
    if (headerEl) {
        headerEl.className = "encabezado-usuario";
        headerEl.innerHTML = `
            <div class="encabezado-izquierda">
                ${urlRegresar ? `
                    <a href="${urlRegresar}" class="boton-regresar solo-movil">
                        <img src="imgs/iconos/regresar.svg" alt="" class="icono icono-blanco">
                    </a>` : ""}
                <a href="inicio.html" class="marca">
                    <img src="imgs/iconos/avion.svg" alt="" class="marca-icono icono-blanco">
                    SKYROUTE
                </a>
            </div>
            <nav class="navegacion-principal">
                <ul>
                    <li><a href="inicio.html" class="navegacion-enlace ${paginaActiva === 'inicio' ? 'activo' : ''}">Inicio</a></li>
                    <li><a href="mis-reservas.html" class="navegacion-enlace ${paginaActiva === 'reservas' ? 'activo' : ''}">Mis Reservas</a></li>
                    <li><a href="contacto.html" class="navegacion-enlace ${paginaActiva === 'contacto' ? 'activo' : ''}">Contacto</a></li>
                    <li class="navegacion-usuario">
                        <span>${correo}</span>
                        <img src="imgs/iconos/usuario.svg" alt="" class="icono icono-blanco">
                    </li>
                    <li>
                        ${autenticado
            ? `<a href="#" id="btn-logout-header" class="navegacion-enlace">Salir</a>`
            : `<a href="index.html" class="navegacion-enlace">Iniciar sesión</a>`}
                    </li>
                </ul>
            </nav>
            <label for="menu-abierto" class="boton-menu">
                <img src="imgs/iconos/menu.svg" alt="" class="icono icono-grande icono-blanco">
            </label>
        `;
    }

    const sidebarEl = document.getElementById("app-sidebar");
    if (sidebarEl) {
        sidebarEl.innerHTML = `
            <input type="checkbox" id="menu-abierto" class="selector-oculto interruptor-menu">
            <div class="menu-lateral-contenedor">
                <label for="menu-abierto" class="capa-oscura"></label>
                <aside class="menu-lateral">
                    <div class="menu-lateral-cabecera">
                        <h2 class="menu-lateral-titulo">Menu</h2>
                        <label for="menu-abierto" class="boton-cerrar">
                            <img src="imgs/iconos/cerrar.svg" alt="" class="icono icono-blanco">
                        </label>
                    </div>
                    <ul class="menu-lateral-lista">
                        <li class="menu-lateral-enlace">
                            <img src="imgs/iconos/usuario.svg" alt="" class="icono icono-blanco">
                            <span>${correo}</span>
                        </li>
                        <li>
                            <a href="inicio.html" class="menu-lateral-enlace ${paginaActiva === 'inicio' ? 'activo' : ''}">
                                <img src="imgs/iconos/${paginaActiva === 'inicio' ? 'avion_amarillo.svg' : 'avion.svg'}" alt="" class="icono ${paginaActiva !== 'inicio' ? 'icono-blanco' : ''}">
                                Inicio
                            </a>
                        </li>
                        <li>
                            <a href="mis-reservas.html" class="menu-lateral-enlace ${paginaActiva === 'reservas' ? 'activo' : ''}">
                                <img src="imgs/iconos/${paginaActiva === 'reservas' ? 'boleto_amarillo.svg' : 'boleto.svg'}" alt="" class="icono ${paginaActiva !== 'reservas' ? 'icono-blanco' : ''}">
                                Mis Reservas
                            </a>
                        </li>
                        <li>
                            <a href="contacto.html" class="menu-lateral-enlace ${paginaActiva === 'contacto' ? 'activo' : ''}">
                                <img src="imgs/iconos/${paginaActiva === 'contacto' ? 'audifonos_amarillo.svg' : 'audifonos.svg'}" alt="" class="icono ${paginaActiva !== 'contacto' ? 'icono-blanco' : ''}">
                                Contacto
                            </a>
                        </li>
                        <li>
                            <a href="#" id="btn-logout-sidebar" class="menu-lateral-enlace">
                                <img src="imgs/iconos/cerrar.svg" alt="" class="icono icono-blanco">
                                ${autenticado ? 'Cerrar sesión' : 'Iniciar sesión'}
                            </a>
                        </li>
                    </ul>
                </aside>
            </div>
        `;
    }

    // Aviso cuando el admin está reservando a nombre de un cliente
    const modoAdmin = getModoAdmin();
    if (modoAdmin && headerEl && !document.getElementById("aviso-modo-admin")) {
        const aviso = document.createElement("div");
        aviso.id = "aviso-modo-admin";
        aviso.style.cssText = "background: var(--color-pendiente); color: var(--color-oscuro);"
            + "padding: 8px 16px; display: flex; gap: 16px; justify-content: center;"
            + "align-items: center; flex-wrap: wrap; font-weight: 600;";
        const texto = document.createElement("span");
        texto.textContent = `Modo administrador: reservando a nombre de ${modoAdmin}`;
        const volver = document.createElement("a");
        volver.href = "#";
        volver.textContent = "Volver al panel";
        volver.style.cssText = "color: inherit; text-decoration: underline;";
        volver.addEventListener("click", (e) => {
            e.preventDefault();
            salirModoAdmin();
        });
        aviso.append(texto, volver);
        headerEl.insertAdjacentElement("beforebegin", aviso);
    }

    const footerEl = document.getElementById("app-footer");
    if (footerEl) {
        footerEl.className = "pie-pagina";
        footerEl.innerHTML = `
            <div class="contenedor">
                <p>&copy; 2026 SkyRoute. Todos los derechos reservados.</p>
            </div>
        `;
    }

    document.getElementById("btn-logout-header")?.addEventListener("click", (e) => {
        e.preventDefault();
        cerrarSesion();
    });
    document.getElementById("btn-logout-sidebar")?.addEventListener("click", (e) => {
        e.preventDefault();
        cerrarSesion();
    });
}