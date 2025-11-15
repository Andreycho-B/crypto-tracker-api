const API_URL = window.location.origin + '/CryptoTrackerApi/crypto';
let dataTable;
let isEditMode = false;
let currentCryptoData = {};

$(document).ready(function() {
    initDataTable();
    loadAllRecords();
    setupEventListeners();
    setMaxDate();
});

function initDataTable() {
    dataTable = $('#cryptoTable').DataTable({
        language: {
            url: '//cdn.datatables.net/plug-ins/1.13.4/i18n/es-ES.json'
        },
        order: [[0, 'desc']],
        pageLength: 10,
        responsive: true
    });
    
    $('#searchTable').on('keyup', function() {
        dataTable.search(this.value).draw();
    });
}

function setupEventListeners() {
    $('#searchCrypto').on('input', debounce(searchCryptocoins, 500));
    
    $(document).on('click', function(e) {
        if (!$(e.target).closest('#searchCrypto, #searchResults').length) {
            $('#searchResults').hide();
        }
    });
    
    $('#cryptoForm').on('submit', handleFormSubmit);
    $('#btnCancel').on('click', resetForm);
}

function setMaxDate() {
    const today = new Date().toISOString().split('T')[0];
    $('#fechaCompra').attr('max', today);
}

function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

function searchCryptocoins() {
    const query = $('#searchCrypto').val().trim();
    
    if (query.length < 2) {
        $('#searchResults').hide();
        return;
    }
    
    $.ajax({
        url: API_URL,
        method: 'GET',
        data: {
            action: 'searchCoins',
            query: query
        },
        success: function(response) {
            if (response.success && response.data.length > 0) {
                displaySearchResults(response.data);
            } else {
                $('#searchResults').html('<div class="crypto-search-item text-center">No se encontraron resultados</div>').show();
            }
        },
        error: function() {
            showAlert('error', 'Error al buscar criptomonedas');
        }
    });
}

function displaySearchResults(coins) {
    let html = '';
    coins.forEach(coin => {
        html += `
            <div class="crypto-search-item" onclick="selectCrypto('${coin.id}')">
                <img src="${coin.image}" alt="${coin.name}">
                <div>
                    <strong>${coin.name}</strong>
                    <br>
                    <small class="text-muted">${coin.symbol}</small>
                </div>
            </div>
        `;
    });
    $('#searchResults').html(html).show();
}

function selectCrypto(coinId) {
    $('#searchResults').hide();
    $('#loadingSpinner').show();
    
    $.ajax({
        url: API_URL,
        method: 'GET',
        data: {
            action: 'getExternal',
            coinId: coinId
        },
        success: function(response) {
            $('#loadingSpinner').hide();
            if (response.success) {
                fillCryptoData(response.data);
            } else {
                showAlert('error', 'Error al obtener datos de la criptomoneda');
            }
        },
        error: function() {
            $('#loadingSpinner').hide();
            showAlert('error', 'Error al conectar con la API');
        }
    });
}

function fillCryptoData(data) {
    currentCryptoData = data;
    
    $('#cryptoId').val(data.id);
    $('#nombre').val(data.name);
    $('#simbolo').val(data.symbol);
    $('#precioActual').val(data.current_price || '0');
    
    $('#cryptoLogo').attr('src', data.image);
    $('#cryptoName').text(data.name + ' (' + data.symbol + ')');
    $('#cryptoPrice').text('$' + formatNumber(data.current_price));
    
    if (data.price_change_24h) {
        const change24h = data.price_change_24h;
        const changeClass = change24h >= 0 ? 'change-positive' : 'change-negative';
        const changeIcon = change24h >= 0 ? '▲' : '▼';
        $('#cryptoChange24h').html(`<span class="${changeClass}">${changeIcon} ${Math.abs(change24h).toFixed(2)}% (24h)</span>`);
    }
    
    if (data.price_change_7d) {
        const change7d = data.price_change_7d;
        const changeClass = change7d >= 0 ? 'change-positive' : 'change-negative';
        const changeIcon = change7d >= 0 ? '▲' : '▼';
        $('#cryptoChange7d').html(`<span class="${changeClass}">${changeIcon} ${Math.abs(change7d).toFixed(2)}% (7d)</span>`);
    }
    
    $('#cryptoInfoCard').slideDown();
}

function handleFormSubmit(e) {
    e.preventDefault();
    
    if (!$('#cryptoId').val()) {
        showAlert('warning', 'Por favor selecciona una criptomoneda primero');
        return;
    }
    
    const formData = {
        coinId: $('#cryptoId').val(),
        nombre: $('#nombre').val(),
        simbolo: $('#simbolo').val(),
        precioActual: $('#precioActual').val() || '0',
        precioCompra: $('#precioCompra').val(),
        cantidadComprada: $('#cantidadComprada').val(),
        cambio24h: currentCryptoData.price_change_24h || null,
        cambio7d: currentCryptoData.price_change_7d || null,
        marketCap: currentCryptoData.market_cap || null,
        volumen24h: currentCryptoData.total_volume || null,
        logoUrl: currentCryptoData.image || null,
        nombreInversor: $('#nombreInversor').val(),
        emailInversor: $('#emailInversor').val(),
        plataforma: $('#plataforma').val(),
        fechaCompra: $('#fechaCompra').val(),
        estrategia: $('#estrategia').val(),
        observaciones: $('#observaciones').val()
    };
    
    if (isEditMode) {
        formData.id = $('#recordId').val();
        formData.codigoRegistro = $('#codigoRegistro').val();
        updateRecord(formData);
    } else {
        createRecord(formData);
    }
}

function createRecord(data) {
    $.ajax({
        url: API_URL + '?action=create',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response.success) {
                showAlert('success', 'Inversión registrada exitosamente');
                resetForm();
                loadAllRecords();
            } else {
                showAlert('error', response.message);
            }
        },
        error: function() {
            showAlert('error', 'Error al guardar el registro');
        }
    });
}

function updateRecord(data) {
    $.ajax({
        url: API_URL + '?action=update',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response.success) {
                showAlert('success', 'Inversión actualizada exitosamente');
                resetForm();
                loadAllRecords();
            } else {
                showAlert('error', response.message);
            }
        },
        error: function() {
            showAlert('error', 'Error al actualizar el registro');
        }
    });
}

function loadAllRecords() {
    $.ajax({
        url: API_URL + '?action=getAll',
        method: 'GET',
        success: function(response) {
            if (response.success) {
                displayRecords(response.data);
            }
        },
        error: function() {
            showAlert('error', 'Error al cargar los registros');
        }
    });
}

function displayRecords(records) {
    dataTable.clear();
    
    records.forEach(record => {
        const row = [
            record.codigoRegistro,
            record.nombre,
            record.simbolo,
            '$' + formatNumber(record.precioCompra),
            formatNumber(record.cantidadComprada),
            '$' + formatNumber(record.valorTotal),
            record.nombreInversor,
            record.plataforma,
            formatDate(record.fechaCompra),
            `<div class="table-actions">
                <button class="btn btn-info btn-sm" onclick="viewDetail(${record.id})" title="Ver detalles">
                    <i class="bi bi-eye"></i>
                </button>
                <button class="btn btn-warning btn-sm" onclick="editRecord(${record.id})" title="Editar">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-danger btn-sm" onclick="deleteRecord(${record.id})" title="Eliminar">
                    <i class="bi bi-trash"></i>
                </button>
            </div>`
        ];
        dataTable.row.add(row);
    });
    
    dataTable.draw();
}

function viewDetail(id) {
    $.ajax({
        url: API_URL + '?action=getById&id=' + id,
        method: 'GET',
        success: function(response) {
            if (response.success && response.data) {
                displayDetailModal(response.data);
            }
        },
        error: function() {
            showAlert('error', 'Error al cargar los detalles');
        }
    });
}

function displayDetailModal(record) {
    const ganancia = (record.precioActual - record.precioCompra) * record.cantidadComprada;
    const porcentajeGanancia = ((record.precioActual - record.precioCompra) / record.precioCompra * 100);
    const gananciaClass = ganancia >= 0 ? 'text-success' : 'text-danger';
    
    const html = `
        <div class="row">
            <div class="col-md-6">
                <h6><strong>Información de la Criptomoneda</strong></h6>
                <p><strong>Código:</strong> ${record.codigoRegistro}</p>
                <p><strong>Nombre:</strong> ${record.nombre}</p>
                <p><strong>Símbolo:</strong> ${record.simbolo}</p>
                <p><strong>Precio Actual:</strong> $${formatNumber(record.precioActual)}</p>
                <p><strong>Cambio 24h:</strong> <span class="${record.cambio24h >= 0 ? 'text-success' : 'text-danger'}">${record.cambio24h}%</span></p>
                <p><strong>Cambio 7d:</strong> <span class="${record.cambio7d >= 0 ? 'text-success' : 'text-danger'}">${record.cambio7d}%</span></p>
            </div>
            <div class="col-md-6">
                <h6><strong>Detalles de la Inversión</strong></h6>
                <p><strong>Precio de Compra:</strong> $${formatNumber(record.precioCompra)}</p>
                <p><strong>Cantidad:</strong> ${formatNumber(record.cantidadComprada)}</p>
                <p><strong>Valor Invertido:</strong> $${formatNumber(record.valorTotal)}</p>
                <p><strong>Ganancia/Pérdida:</strong> <span class="${gananciaClass}">$${formatNumber(ganancia)} (${porcentajeGanancia.toFixed(2)}%)</span></p>
                <p><strong>Plataforma:</strong> ${record.plataforma}</p>
                <p><strong>Estrategia:</strong> ${record.estrategia}</p>
            </div>
        </div>
        <div class="row mt-3">
            <div class="col-md-12">
                <h6><strong>Información del Inversor</strong></h6>
                <p><strong>Nombre:</strong> ${record.nombreInversor}</p>
                <p><strong>Email:</strong> ${record.emailInversor}</p>
    <p><strong>Fecha de Compra:</strong> ${formatDate(record.fechaCompra)}</p>
                <p><strong>Fecha de Registro:</strong> ${formatDateTime(record.fechaRegistro)}</p>
            </div>
        </div>
        ${record.observaciones ? `
        <div class="row mt-3">
            <div class="col-md-12">
                <h6><strong>Observaciones</strong></h6>
                <p>${record.observaciones}</p>
            </div>
        </div>
        ` : ''}
    `;
    
    $('#detailContent').html(html);
    new bootstrap.Modal(document.getElementById('detailModal')).show();
}

function editRecord(id) {
    $.ajax({
        url: API_URL + '?action=getById&id=' + id,
        method: 'GET',
        success: function(response) {
            if (response.success && response.data) {
                fillFormForEdit(response.data);
                $('html, body').animate({ scrollTop: 0 }, 500);
            }
        },
        error: function() {
            showAlert('error', 'Error al cargar el registro');
        }
    });
}

function fillFormForEdit(record) {
    isEditMode = true;
    
    $('#recordId').val(record.id);
    $('#codigoRegistro').val(record.codigoRegistro);
    $('#cryptoId').val(record.coinId);
    $('#nombre').val(record.nombre);
    $('#simbolo').val(record.simbolo);
    $('#precioActual').val(record.precioActual);
    $('#precioCompra').val(record.precioCompra);
    $('#cantidadComprada').val(record.cantidadComprada);
    $('#nombreInversor').val(record.nombreInversor);
    $('#emailInversor').val(record.emailInversor);
    $('#plataforma').val(record.plataforma);
    $('#fechaCompra').val(record.fechaCompra);
    $('#estrategia').val(record.estrategia);
    $('#observaciones').val(record.observaciones);
    
    if (record.logoUrl) {
        currentCryptoData.image = record.logoUrl;
        $('#cryptoLogo').attr('src', record.logoUrl);
        $('#cryptoName').text(record.nombre + ' (' + record.simbolo + ')');
        $('#cryptoPrice').text('$' + formatNumber(record.precioActual));
        
        if (record.cambio24h) {
            const changeClass = record.cambio24h >= 0 ? 'change-positive' : 'change-negative';
            const changeIcon = record.cambio24h >= 0 ? '▲' : '▼';
            $('#cryptoChange24h').html(`<span class="${changeClass}">${changeIcon} ${Math.abs(record.cambio24h).toFixed(2)}% (24h)</span>`);
        }
        
        if (record.cambio7d) {
            const changeClass = record.cambio7d >= 0 ? 'change-positive' : 'change-negative';
            const changeIcon = record.cambio7d >= 0 ? '▲' : '▼';
            $('#cryptoChange7d').html(`<span class="${changeClass}">${changeIcon} ${Math.abs(record.cambio7d).toFixed(2)}% (7d)</span>`);
        }
        
        $('#cryptoInfoCard').slideDown();
    }
    
    $('#btnSubmit').html('<i class="bi bi-save"></i> Actualizar Inversión');
}

function deleteRecord(id) {
    Swal.fire({
        title: '¿Estás seguro?',
        text: "Esta acción no se puede revertir",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#ef4444',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then((result) => {
        if (result.isConfirmed) {
            $.ajax({
                url: API_URL + '?id=' + id,
                method: 'DELETE',
                success: function(response) {
                    if (response.success) {
                        showAlert('success', 'Registro eliminado exitosamente');
                        loadAllRecords();
                    } else {
                        showAlert('error', response.message);
                    }
                },
                error: function() {
                    showAlert('error', 'Error al eliminar el registro');
                }
            });
        }
    });
}

function resetForm() {
    $('#cryptoForm')[0].reset();
    $('#recordId').val('');
    $('#codigoRegistro').val('');
    $('#cryptoId').val('');
    $('#cryptoInfoCard').slideUp();
    $('#searchCrypto').val('');
    $('#searchResults').hide();
    isEditMode = false;
    currentCryptoData = {};
    $('#btnSubmit').html('<i class="bi bi-save"></i> Guardar Inversión');
}

function formatNumber(number) {
    if (!number) return '0.00';
    return parseFloat(number).toLocaleString('en-US', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 8
    });
}

function formatDate(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('es-ES', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    });
}

function formatDateTime(dateTimeString) {
    if (!dateTimeString) return '';
    const date = new Date(dateTimeString);
    return date.toLocaleString('es-ES', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function showAlert(type, message) {
    const icons = {
        success: 'success',
        error: 'error',
        warning: 'warning',
        info: 'info'
    };
    
    Swal.fire({
        icon: icons[type] || 'info',
        title: type === 'success' ? '¡Éxito!' : type === 'error' ? 'Error' : 'Atención',
        text: message,
        confirmButtonColor: '#6366f1',
        timer: 3000,
        timerProgressBar: true
    });
}