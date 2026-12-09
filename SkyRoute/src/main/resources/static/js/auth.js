document.addEventListener("DOMContentLoaded", () => {
    renderizarLayout("auth");

    // Si ya tiene sesión activa redirige directo a inicio.html
    if (getToken()) {
        window.location.href = "inicio.html";
        return;
    }

    const mensajeEl = document.getElementById("mensaje-estado");

    function mostrarMensaje(texto, esError = true) {
        if (!mensajeEl) return;
        mensajeEl.textContent = texto;
        mensajeEl.style.display = "block";
        mensajeEl.style.color = esError ? "#d93025" : "#188038";
    }

    const params = new URLSearchParams(window.location.search);
    if (params.get("registrado") === "true") {
        mostrarMensaje("Cuenta creada con éxito. Ya puedes iniciar sesión.", false);
    }

    // Ojo de la contraseña
    document.querySelectorAll(".toggle-password").forEach((icono) => {
        icono.addEventListener("click", () => {
            const input = icono.parentElement.querySelector("input");
            if (input) {
                input.type = input.type === "password" ? "text" : "password";
            }
        });
    });

    // Login POST
    const formLogin = document.getElementById("form-login");
    if (formLogin) {
        formLogin.addEventListener("submit", async (e) => {
            e.preventDefault();
            const btn = document.getElementById("btn-login");
            btn.disabled = true;
            btn.textContent = "Iniciando sesión...";

            try {
                const payload = {
                    correo: document.getElementById("login-correo").value.trim(),
                    contrasenia: document.getElementById("login-contrasenia").value
                };

                const data = await apiFetch("/auth/sesiones", {
                    method: "POST",
                    body: JSON.stringify(payload)
                });

                localStorage.setItem("skyroute_token", data.token);
                localStorage.removeItem("skyroute_modo_admin");
                window.location.href = "inicio.html";
            } catch (error) {
                mostrarMensaje(error.message || "Correo o contraseña incorrectos", true);
                btn.disabled = false;
                btn.textContent = "Iniciar Sesión";
            }
        });
    }

    // Registro POST
    const formRegistro = document.getElementById("form-registro");
    if (formRegistro) {
        formRegistro.addEventListener("submit", async (e) => {
            e.preventDefault();

            const contrasenia = document.getElementById("reg-contrasenia").value;
            const confirmar = document.getElementById("reg-confirmar").value;

            if (contrasenia !== confirmar) {
                mostrarMensaje("Las contraseñas no coinciden.", true);
                return;
            }

            const btn = document.getElementById("btn-registro");
            btn.disabled = true;
            btn.textContent = "Creando cuenta...";

            try {
                const payload = {
                    nombreCompleto: document.getElementById("reg-nombre").value.trim(),
                    correo: document.getElementById("reg-correo").value.trim(),
                    telefono: document.getElementById("reg-telefono").value.trim(),
                    contrasenia: contrasenia,
                    confirmarContrasenia: confirmar
                };

                const data = await apiFetch("/auth/usuarios", {
                    method: "POST",
                    body: JSON.stringify(payload)
                });

                // Inicia sesión automáticamente con el token devuelto y manda a inicio.html
                localStorage.setItem("skyroute_token", data.token);
                localStorage.removeItem("skyroute_modo_admin");
                window.location.href = "inicio.html";
            } catch (error) {
                mostrarMensaje(error.message || "No se pudo completar el registro", true);
                btn.disabled = false;
                btn.textContent = "Registrarse";
            }
        });
    }
});