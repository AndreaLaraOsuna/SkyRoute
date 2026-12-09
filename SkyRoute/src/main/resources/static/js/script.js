// ---------- modales ----------

function abrirModal(id) {
    document.getElementById(id).classList.add('visible');
}

function cerrarModal(id) {
    document.getElementById(id).classList.remove('visible');
}

// la X y los botones "Cancelar" de los modales
document.querySelectorAll('[data-cerrar-modal]').forEach(function (boton) {
    boton.addEventListener('click', function () {
        cerrarModal(boton.closest('.modal-fondo').id);
    });
});

document.querySelectorAll('[data-abrir-modal]').forEach(function (boton) {
    boton.addEventListener('click', function () {
        abrirModal(boton.dataset.abrirModal);
    });
});

// si dan clic afuera de la ventanita también se cierra
document.querySelectorAll('.modal-fondo').forEach(function (fondo) {
    fondo.addEventListener('click', function (evento) {
        if (evento.target === fondo) {
            cerrarModal(fondo.id);
        }
    });
});

// bloqueos flitros

(function () {
    var form = document.getElementById('form-bloqueo');
    if (!form) return;

    var filas = Array.from(form.querySelectorAll('.fila-vuelo'));
    var checkTodas = document.getElementById('seleccionar-todas');
    var mensajeVacio = document.getElementById('sin-vuelos-periodo');
    var tipoHoras = document.getElementById('tipo-horas');
    var desde = document.getElementById('bloqueo-desde');
    var hasta = document.getElementById('bloqueo-hasta');
    var fecha = document.getElementById('bloqueo-fecha');
    var horaInicio = document.getElementById('bloqueo-hora-inicio');
    var horaFin = document.getElementById('bloqueo-hora-fin');

    if (filas.length === 0) return;

    function estaEnPeriodo(fila) {
        var f = fila.dataset.fecha;
        var h = fila.dataset.hora;
        if (tipoHoras.checked) {
            if (!fecha.value) return false;
            if (f !== fecha.value) return false;
            if (horaInicio.value && h < horaInicio.value) return false;
            if (horaFin.value && h > horaFin.value) return false;
            return true;
        }
        if (!desde.value && !hasta.value) return false;
        if (desde.value && f < desde.value) return false;
        if (hasta.value && f > hasta.value) return false;
        return true;
    }

    function filasVisibles() {
        return filas.filter(function (fila) { return !fila.hidden; });
    }

    // check del encabezado refleja si están todos, algunos o ninguno de los visibles
    function actualizarCheckTodas() {
        var visibles = filasVisibles();
        var marcadas = visibles.filter(function (fila) {
            return fila.querySelector('.check-ruta').checked;
        }).length;
        checkTodas.disabled = visibles.length === 0;
        checkTodas.checked = visibles.length > 0 && marcadas === visibles.length;
        checkTodas.indeterminate = marcadas > 0 && marcadas < visibles.length;
    }

    function filtrar() {
        var hayPeriodo = tipoHoras.checked ? !!fecha.value : !!(desde.value || hasta.value);
        filas.forEach(function (fila) {
            var mostrar = estaEnPeriodo(fila);
            fila.hidden = !mostrar;
            // si el vuelo ya no entra en el periodo se desmarca para que no se mande
            if (!mostrar) fila.querySelector('.check-ruta').checked = false;
        });
        var hayVisibles = filasVisibles().length > 0;
        mensajeVacio.textContent = hayPeriodo
            ? 'No hay vuelos en ese periodo.'
            : 'Selecciona el periodo para ver los vuelos que se pueden bloquear.';
        mensajeVacio.hidden = hayVisibles;
        actualizarCheckTodas();
    }

    checkTodas.addEventListener('change', function () {
        filasVisibles().forEach(function (fila) {
            fila.querySelector('.check-ruta').checked = checkTodas.checked;
        });
        actualizarCheckTodas();
    });

    filas.forEach(function (fila) {
        var check = fila.querySelector('.check-ruta');
        check.addEventListener('change', actualizarCheckTodas);
        // clic en cualquier parte de la fila marca/desmarca el vuelo
        fila.addEventListener('click', function (evento) {
            if (evento.target === check) return;
            check.checked = !check.checked;
            actualizarCheckTodas();
        });
    });

    // "hasta" no puede ser antes de "desde"
    desde.addEventListener('change', function () {
        hasta.min = desde.value || desde.min;
        if (desde.value && hasta.value && hasta.value < desde.value) hasta.value = desde.value;
    });

    [desde, hasta, fecha, horaInicio, horaFin].forEach(function (campo) {
        campo.addEventListener('input', filtrar);
        campo.addEventListener('change', filtrar);
    });
    form.querySelectorAll('input[name="tipo"]').forEach(function (radio) {
        radio.addEventListener('change', filtrar);
    });

    filtrar();
})();

// Horarios - Actualizar vuelo: el check del encabezado marca/desmarca todos los vuelos
(function () {
    var form = document.getElementById('form-horario');
    if (!form) return;

    var checkTodas = form.querySelector('#seleccionar-todas');
    var checks = Array.from(form.querySelectorAll('.check-ruta'));
    if (!checkTodas || checks.length === 0) return;

    // El encabezado refleja si están marcados todos, algunos (guion) o ninguno
    function actualizarCheckTodas() {
        var marcadas = checks.filter(function (c) { return c.checked; }).length;
        checkTodas.checked = marcadas === checks.length;
        checkTodas.indeterminate = marcadas > 0 && marcadas < checks.length;
    }

    checkTodas.addEventListener('change', function () {
        checks.forEach(function (c) { c.checked = checkTodas.checked; });
        actualizarCheckTodas();
    });

    checks.forEach(function (check) {
        check.addEventListener('change', actualizarCheckTodas);
        check.closest('tr').addEventListener('click', function (evento) {
            if (evento.target === check) return;
            check.checked = !check.checked;
            actualizarCheckTodas();
        });
    });

    // Por si la página regresó de un error con vuelos ya marcados
    actualizarCheckTodas();
})();

// Horarios: al cambiar de pestaña se quita el mensaje de error
// Las dos pestañas comparten el mismo aviso (va arriba de ambos formularios),
// así que el error de una pestaña no debe quedarse visible en la otra.
(function () {
    var pestanas = document.querySelectorAll('input[name="pestana-horarios"]');
    if (pestanas.length === 0) return;

    pestanas.forEach(function (pestana) {
        pestana.addEventListener('change', function () {
            // Se quita del todo: .alerta tiene display:flex en el CSS y eso le gana al atributo hidden
            document.querySelectorAll('.horarios-pestanas .alerta').forEach(function (alerta) {
                alerta.remove();
            });
        });
    });
})();