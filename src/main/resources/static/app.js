const API_BASE = '/api';
let timerInterval;
let timeLeft = 180;
let currentDoc = null;

document.addEventListener('DOMContentLoaded', () => {
    checkCajeroStatus();

    document.getElementById('btn-login').addEventListener('click', handleLogin);
    document.getElementById('btn-logout').addEventListener('click', logout);
    document.getElementById('nav-retiro').addEventListener('click', () => showView('retiro-view'));
    document.getElementById('nav-transferir').addEventListener('click', () => showView('transfer-view'));
    document.getElementById('btn-retirar').addEventListener('click', handleRetiro);
    document.getElementById('btn-transferir').addEventListener('click', handleTransferencia);

    // Activity tracking para reiniciar el tiempo de 180s
    ['click', 'keypress', 'scroll', 'mousemove'].forEach(evt => {
        document.addEventListener(evt, resetTimerActive);
    });
});

async function checkCajeroStatus() {
    try {
        const res = await fetch(`${API_BASE}/cajero/status`);
        const data = await res.json();

        const statusEl = document.getElementById('cajero-status-message');
        const statusBar = document.getElementById('status-bar');

        statusBar.classList.remove('hidden');
        statusEl.innerText = data.mensaje;

        if (data.todosDisponibles) {
            statusBar.style.borderLeft = '4px solid #22c55e';
        } else {
            statusBar.style.borderLeft = '4px solid #eab308';
        }
    } catch (e) {
        console.error(e);
    }
}

async function handleLogin() {
    const doc = document.getElementById('documento').value;
    const pin = document.getElementById('pin').value;
    const errorEl = document.getElementById('login-error');

    if (!doc || !pin) {
        errorEl.innerText = "Por favor, llene todos los campos.";
        return;
    }

    errorEl.innerText = "Verificando...";

    try {
        const res = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ documento: doc, pin: pin })
        });
        const data = await res.json();

        if (data.exito) {
            currentDoc = doc;
            document.getElementById('user-name').innerText = data.cliente.nombre;
            updateBalanceUI(data.cliente.saldo);
            showDashboard();
            startTimer();
        } else {
            errorEl.innerText = data.mensaje;
        }
    } catch (e) {
        errorEl.innerText = "Error de conexión con el servidor.";
    }
}

async function updateBalance() {
    if (!currentDoc) return;
    try {
        const res = await fetch(`${API_BASE}/cliente/${currentDoc}/saldo`);
        const data = await res.json();
        if (data.exito) updateBalanceUI(data.saldo);
    } catch (e) { console.error(e); }
}

function updateBalanceUI(saldo) {
    document.getElementById('user-balance').innerText = `$ ${saldo.toLocaleString('es-CO')}`;
}

async function handleRetiro() {
    const monto = parseFloat(document.getElementById('monto-retiro').value);
    const msgEl = document.getElementById('retiro-msg');

    if (isNaN(monto) || monto <= 0) {
        msgEl.className = 'status-msg';
        msgEl.innerText = "Monto inválido.";
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/cliente/${currentDoc}/retirar`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ monto })
        });
        const data = await res.json();

        if (data.exito) {
            msgEl.className = 'status-msg success';
            msgEl.innerText = data.mensaje;
            updateBalance();
            setTimeout(() => { showDashboard(); msgEl.innerText = ''; }, 3000);
        } else {
            msgEl.className = 'status-msg';
            msgEl.innerText = data.mensaje;
        }
    } catch (e) {
        msgEl.className = 'status-msg';
        msgEl.innerText = "Error procesando el retiro.";
    }
}

async function handleTransferencia() {
    const docDestino = document.getElementById('doc-destino').value;
    const monto = parseFloat(document.getElementById('monto-transferir').value);
    const msgEl = document.getElementById('transfer-msg');

    if (!docDestino || isNaN(monto) || monto <= 0) {
        msgEl.className = 'status-msg';
        msgEl.innerText = "Complete todos los campos correctamente.";
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/cliente/${currentDoc}/transferir`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ docDestino, monto })
        });
        const data = await res.json();

        if (data.exito) {
            msgEl.className = 'status-msg success';
            msgEl.innerText = data.mensaje;
            updateBalance();
            setTimeout(() => { showDashboard(); msgEl.innerText = ''; }, 3000);
        } else {
            msgEl.className = 'status-msg';
            msgEl.innerText = data.mensaje;
        }
    } catch (e) {
        msgEl.className = 'status-msg';
        msgEl.innerText = "Error procesando transferencia.";
    }
}

// Visual Management
function showView(viewId) {
    // 1. Ocultar todas las vistas inmediatamente
    document.querySelectorAll('.view').forEach(el => {
        el.classList.remove('active');
        el.classList.add('hidden');
    });

    // 2. Mostrar la nueva vista
    const target = document.getElementById(viewId);
    if (target) {
        target.classList.remove('hidden');
        // Un ligero retraso para permitir que el display:block se aplique antes de animar opacidad
        setTimeout(() => target.classList.add('active'), 10);
    }
}

function showDashboard() {
    showView('dashboard-view');
}

// Security & Timeout Logic
function startTimer() {
    timeLeft = 180;
    clearInterval(timerInterval);
    updateTimerUI();
    timerInterval = setInterval(() => {
        timeLeft--;
        updateTimerUI();
        if (timeLeft <= 0) {
            forceLogout();
        }
    }, 1000);
}

function updateTimerUI() {
    // UI removed for simplicity as per requirement
}

function resetTimerActive() {
    if (currentDoc && timeLeft > 0) {
        timeLeft = 180;
    }
}

async function forceLogout() {
    clearInterval(timerInterval);

    // Fetch last balance to show in modal
    let finalBalance = "$ 0.00";
    try {
        const res = await fetch(`${API_BASE}/cliente/${currentDoc}/saldo`);
        const data = await res.json();
        if (data.exito) {
            finalBalance = `$ ${data.saldo.toLocaleString('es-CO')}`;
        }
    } catch (e) { }

    currentDoc = null;
    document.getElementById('final-balance-msg').innerText = `Tu saldo final fue de: ${finalBalance}`;
    document.getElementById('timeout-modal').classList.remove('hidden');
}

function logout() {
    fetch(`${API_BASE}/cliente/${currentDoc}/saldo`)
        .then(r => r.json())
        .then(data => {
            if (data.exito) {
                alert(`Cerrando sesión. Saldo final: $ ${data.saldo.toLocaleString('es-CO')}`);
            }
            location.reload();
        }).catch(e => location.reload());
}
