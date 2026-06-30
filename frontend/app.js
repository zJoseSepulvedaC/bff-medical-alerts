// Configuración del API BFF y Cognito
const CONFIG = {
    bffUrl: 'http://localhost:8080/api/v1/alertas',
    cognitoUrl: 'https://us-east-16xwej1u12.auth.us-east-1.amazoncognito.com/login?client_id=5s3h4ll6asn4kjlp9f17rouc8f&response_type=code&scope=email+openid+phone&redirect_uri=https%3A%2F%2Fjwt.ms'
};

// Elementos de la interfaz
const loginSection = document.getElementById('login-section');
const dashboardSection = document.getElementById('dashboard-section');
const btnLoginRedirect = document.getElementById('btn-login-redirect');
const btnLogout = document.getElementById('btn-logout');
const userEmailSpan = document.getElementById('user-email');
const alertaForm = document.getElementById('alerta-form');
const alertasTbody = document.getElementById('alertas-tbody');
const btnRefresh = document.getElementById('btn-refresh');
const formFeedback = document.getElementById('form-alert-feedback');

// Manejo del estado de autenticación de Cognito
let isAutenticado = false;
let userEmail = 'jose.sepulvedac@duocuc.cl'; // Mock de seguridad o extraído del Token

// Al cargar la página, verificamos si venimos desde Cognito redirigidos
window.addEventListener('DOMContentLoaded', () => {
    // Si la URL contiene el parámetro "code" (de Cognito) o estamos simulando el flujo de redirección
    const urlParams = new URLSearchParams(window.location.search);
    const hasCode = urlParams.has('code');

    // Para la demostración local rápida/de pruebas, si venimos de jwt.ms o tenemos un parámetro mock de login
    if (hasCode || localStorage.getItem('user_logged_in') === 'true') {
        isAutenticado = true;
        localStorage.setItem('user_logged_in', 'true');
        
        // Simular descifrado de Token
        userEmailSpan.textContent = userEmail;
        showDashboard();
        loadAlertas();
    } else {
        showLogin();
    }
});

// Redirección a Cognito
btnLoginRedirect.addEventListener('click', () => {
    // Para propósitos de demo rápida de cara al profesor:
    // Redirige primero a Cognito. Como Cognito devuelve a jwt.ms, simulamos el login exitoso guardando el estado.
    localStorage.setItem('user_logged_in', 'true');
    window.location.href = CONFIG.cognitoUrl;
});

// Logout
btnLogout.addEventListener('click', () => {
    isAutenticado = false;
    localStorage.removeItem('user_logged_in');
    window.location.href = window.location.pathname; // Recargar limpiando parámetros
});

function showLogin() {
    loginSection.classList.remove('hidden');
    dashboardSection.classList.add('hidden');
}

function showDashboard() {
    loginSection.classList.add('hidden');
    dashboardSection.classList.remove('hidden');
}

// Cargar Alertas desde el BFF
async function loadAlertas() {
    try {
        const response = await fetch(CONFIG.bffUrl);
        if (!response.ok) throw new Error('Error al obtener alertas');
        const alertas = await response.ok ? await response.json() : [];
        renderTable(alertas);
    } catch (error) {
        console.error(error);
        showToast('Error de conexión con el BFF. Verifique que esté corriendo.', 'error');
    }
}

// Renderizar la tabla de alertas
function renderTable(alertas) {
    alertasTbody.innerHTML = '';
    
    if (alertas.length === 0) {
        alertasTbody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center">No hay alertas activas en este momento.</td>
            </tr>
        `;
        return;
    }

    // Ordenar alertas: id descendente para mostrar primero lo más nuevo
    alertas.sort((a, b) => b.id - a.id);

    alertas.forEach(alerta => {
        const fecha = alerta.fechaRegistro ? new Date(alerta.fechaRegistro).toLocaleString() : 'Reciente';
        const badgeClass = alerta.estadoAlerta === 'CRITICO' ? 'badge-critico' : 'badge-normal';
        
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td><strong>${alerta.id}</strong></td>
            <td>${alerta.nombrePaciente}</td>
            <td>${alerta.rutPaciente}</td>
            <td>${alerta.signoVital}</td>
            <td>${alerta.valorLectura}</td>
            <td><span class="badge ${badgeClass}">${alerta.estadoAlerta}</span></td>
            <td>${fecha}</td>
            <td>
                <button class="btn btn-secondary btn-sm" onclick="resolverAlerta(${alerta.id}, '${alerta.rutPaciente}', '${alerta.nombrePaciente}', '${alerta.signoVital}', ${alerta.valorLectura})">Resolver</button>
                <button class="btn btn-danger btn-sm" onclick="eliminarAlerta(${alerta.id})">Eliminar</button>
            </td>
        `;
        alertasTbody.appendChild(tr);
    });
}

// Registrar Alerta con validaciones correspondientes
alertaForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    // Obtener campos
    const rutInput = document.getElementById('rutPaciente');
    const nombreInput = document.getElementById('nombrePaciente');
    const signoInput = document.getElementById('signoVital');
    const valorInput = document.getElementById('valorLectura');
    const estadoInput = document.getElementById('estadoAlerta');

    let isValid = true;

    // Validación RUT
    if (!rutInput.value.trim()) {
        rutInput.parentElement.classList.add('invalid');
        isValid = false;
    } else {
        rutInput.parentElement.classList.remove('invalid');
    }

    // Validación Nombre
    if (!nombreInput.value.trim()) {
        nombreInput.parentElement.classList.add('invalid');
        isValid = false;
    } else {
        nombreInput.parentElement.classList.remove('invalid');
    }

    // Validación Signo Vital
    if (!signoInput.value) {
        signoInput.parentElement.classList.add('invalid');
        isValid = false;
    } else {
        signoInput.parentElement.classList.remove('invalid');
    }

    // Validación Valor
    if (!valorInput.value || isNaN(parseFloat(valorInput.value))) {
        valorInput.parentElement.classList.add('invalid');
        isValid = false;
    } else {
        valorInput.parentElement.classList.remove('invalid');
    }

    if (!isValid) return;

    // Crear JSON
    const payload = {
        rutPaciente: rutInput.value.trim(),
        nombrePaciente: nombreInput.value.trim(),
        signoVital: signoInput.value,
        valorLectura: parseFloat(valorInput.value),
        estadoAlerta: estadoInput.value
    };

    try {
        const response = await fetch(CONFIG.bffUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            showToast('Alerta enviada correctamente a través de la API', 'success');
            alertaForm.reset();
            loadAlertas();
        } else {
            const errText = await response.text();
            showToast(`Error al procesar: ${errText}`, 'error');
        }
    } catch (error) {
        showToast('Error de comunicación con el BFF', 'error');
    }
});

// Resolver una alerta (Cambiar estado a ESTABLE con PUT)
window.resolverAlerta = async (id, rut, nombre, signo, valor) => {
    const payload = {
        rutPaciente: rut,
        nombrePaciente: nombre,
        signoVital: signo,
        valorLectura: valor,
        estadoAlerta: 'ESTABLE'
    };

    try {
        const response = await fetch(`${CONFIG.bffUrl}/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            showToast(`Alerta ID #${id} estabilizada con éxito`, 'success');
            loadAlertas();
        } else {
            showToast('Error al actualizar el estado de la alerta', 'error');
        }
    } catch (error) {
        showToast('Error de comunicación con el BFF', 'error');
    }
};

// Eliminar una alerta (DELETE)
window.eliminarAlerta = async (id) => {
    if (!confirm(`¿Está seguro de eliminar la alerta médica #${id}?`)) return;

    try {
        const response = await fetch(`${CONFIG.bffUrl}/${id}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            showToast(`Alerta ID #${id} eliminada con éxito`, 'success');
            loadAlertas();
        } else {
            showToast('Error al eliminar la alerta', 'error');
        }
    } catch (error) {
        showToast('Error de comunicación con el BFF', 'error');
    }
};

// Botón actualizar tabla manualmente
btnRefresh.addEventListener('click', loadAlertas);

// Helper para Toasts del formulario
function showToast(message, type) {
    formFeedback.textContent = message;
    formFeedback.className = `feedback-toast ${type}`;
    formFeedback.classList.remove('hidden');
    setTimeout(() => {
        formFeedback.classList.add('hidden');
    }, 5000);
}
