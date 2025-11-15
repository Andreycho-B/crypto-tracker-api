<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Crypto Tracker - Sistema de Registro de Criptomonedas</title>
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css" rel="stylesheet">
    <link href="https://cdn.datatables.net/1.13.4/css/dataTables.bootstrap5.min.css" rel="stylesheet">
    
    <style>
        :root {
            --primary-color: #6366f1;
            --secondary-color: #8b5cf6;
            --success-color: #10b981;
            --danger-color: #ef4444;
            --warning-color: #f59e0b;
            --dark-color: #1e293b;
        }
        
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        
        .main-container {
            background: white;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            padding: 2rem;
            margin-top: 2rem;
            margin-bottom: 2rem;
        }
        
        .header-section {
            background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
            color: white;
            padding: 2rem;
            border-radius: 15px;
            margin-bottom: 2rem;
            text-align: center;
        }
        
        .header-section h1 {
            font-weight: 700;
            margin-bottom: 0.5rem;
        }
        
        .header-section p {
            margin: 0;
            opacity: 0.9;
        }
        
        .card {
            border: none;
            border-radius: 15px;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
            margin-bottom: 2rem;
        }
        
        .card-header {
            background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
            color: white;
            border-radius: 15px 15px 0 0 !important;
            padding: 1rem 1.5rem;
            font-weight: 600;
        }
        
        .btn-primary {
            background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
            border: none;
            border-radius: 10px;
            padding: 0.6rem 1.5rem;
            font-weight: 600;
            transition: all 0.3s;
        }
        
        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(99, 102, 241, 0.4);
        }
        
        .form-control, .form-select {
            border-radius: 10px;
            border: 2px solid #e2e8f0;
            padding: 0.6rem 1rem;
            transition: all 0.3s;
        }
        
        .form-control:focus, .form-select:focus {
            border-color: var(--primary-color);
            box-shadow: 0 0 0 0.2rem rgba(99, 102, 241, 0.25);
        }
        
        .crypto-search-results {
            position: absolute;
            width: 100%;
            background: white;
            border: 2px solid #e2e8f0;
            border-radius: 10px;
            max-height: 300px;
            overflow-y: auto;
            z-index: 1000;
            display: none;
            margin-top: 5px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.1);
        }
        
        .crypto-search-item {
            padding: 1rem;
            cursor: pointer;
            border-bottom: 1px solid #f1f5f9;
            transition: all 0.2s;
            display: flex;
            align-items: center;
            gap: 1rem;
        }
        
        .crypto-search-item:hover {
            background: #f8fafc;
        }
        
        .crypto-search-item img {
            width: 32px;
            height: 32px;
            border-radius: 50%;
        }
        
        .crypto-info-card {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 1.5rem;
            border-radius: 15px;
            margin-bottom: 1.5rem;
            display: none;
        }
        
        .crypto-logo {
            width: 60px;
            height: 60px;
            border-radius: 50%;
            border: 3px solid white;
        }
        
        .price-badge {
            background: rgba(255,255,255,0.2);
            padding: 0.5rem 1rem;
            border-radius: 10px;
            font-weight: 600;
            font-size: 1.2rem;
        }
        
        .change-positive {
            color: var(--success-color);
            font-weight: 600;
        }
        
        .change-negative {
            color: var(--danger-color);
            font-weight: 600;
        }
        
        .table-actions {
            display: flex;
            gap: 0.5rem;
            justify-content: center;
        }
        
        .btn-sm {
            border-radius: 8px;
            padding: 0.4rem 0.8rem;
        }
        
        .badge {
            border-radius: 8px;
            padding: 0.4rem 0.8rem;
            font-weight: 600;
        }
        
        .modal-content {
            border-radius: 15px;
            border: none;
        }
        
        .modal-header {
            background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
            color: white;
            border-radius: 15px 15px 0 0;
        }
        
        .loading-spinner {
            display: none;
            text-align: center;
            padding: 2rem;
        }
        
        .spinner-border {
            width: 3rem;
            height: 3rem;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="main-container">
            <div class="header-section">
                <h1><i class="bi bi-currency-bitcoin"></i> Crypto Tracker</h1>
                <p>Sistema de Registro y Seguimiento de Inversiones en Criptomonedas</p>
            </div>

            <div class="card">
                <div class="card-header">
                    <i class="bi bi-plus-circle"></i> Registrar Nueva Inversión
                </div>
                <div class="card-body">
                    <form id="cryptoForm">
                        <div class="row">
                            <div class="col-md-12 mb-3 position-relative">
                                <label class="form-label"><i class="bi bi-search"></i> Buscar Criptomoneda</label>
                                <input type="text" class="form-control" id="searchCrypto" placeholder="Buscar por nombre o símbolo (ej: Bitcoin, BTC)">
                                <div class="crypto-search-results" id="searchResults"></div>
                            </div>
                        </div>

                        <div class="crypto-info-card" id="cryptoInfoCard">
                            <div class="row align-items-center">
                                <div class="col-md-2 text-center">
                                    <img id="cryptoLogo" class="crypto-logo" src="" alt="Logo">
                                </div>
                                <div class="col-md-10">
                                    <h4 id="cryptoName"></h4>
                                    <div class="d-flex gap-3 align-items-center flex-wrap">
                                        <span class="price-badge" id="cryptoPrice"></span>
                                        <span id="cryptoChange24h"></span>
                                        <span id="cryptoChange7d"></span>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <input type="hidden" id="cryptoId" name="coinId">
                        <input type="hidden" id="recordId" name="id">
                        <input type="hidden" id="codigoRegistro" name="codigoRegistro">

                        <div class="row">
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Nombre</label>
                                <input type="text" class="form-control" id="nombre" name="nombre" readonly>
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Símbolo</label>
                                <input type="text" class="form-control" id="simbolo" name="simbolo" readonly>
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Precio Actual (USD)</label>
                                <input type="text" class="form-control" id="precioActual" name="precioActual" readonly>
                            </div>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Precio de Compra (USD) *</label>
                                <input type="number" step="0.00000001" class="form-control" id="precioCompra" name="precioCompra" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Cantidad Comprada *</label>
                                <input type="number" step="0.00000001" class="form-control" id="cantidadComprada" name="cantidadComprada" required>
                            </div>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Nombre del Inversor *</label>
                                <input type="text" class="form-control" id="nombreInversor" name="nombreInversor" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Email del Inversor *</label>
                                <input type="email" class="form-control" id="emailInversor" name="emailInversor" required>
                            </div>
                        </div>

                        <div class="row">
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Plataforma *</label>
                                <select class="form-select" id="plataforma" name="plataforma" required>
                                    <option value="">Seleccione...</option>
                                    <option value="Binance">Binance</option>
                                    <option value="Coinbase">Coinbase</option>
                                    <option value="Kraken">Kraken</option>
                                    <option value="Bitso">Bitso</option>
                                    <option value="KuCoin">KuCoin</option>
                                    <option value="Otra">Otra</option>
                                </select>
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Fecha de Compra *</label>
                                <input type="date" class="form-control" id="fechaCompra" name="fechaCompra" required>
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Estrategia *</label>
                                <select class="form-select" id="estrategia" name="estrategia" required>
                                    <option value="">Seleccione...</option>
                                    <option value="Largo plazo">Largo plazo (HODL)</option>
                                    <option value="Mediano plazo">Mediano plazo</option>
                                    <option value="Trading">Trading</option>
                                    <option value="Swing Trading">Swing Trading</option>
                                    <option value="Day Trading">Day Trading</option>
                                </select>
                            </div>
                        </div>

                        <div class="row">
                            <div class="col-md-12 mb-3">
                                <label class="form-label">Observaciones</label>
                                <textarea class="form-control" id="observaciones" name="observaciones" rows="3" placeholder="Notas adicionales sobre esta inversión..."></textarea>
                            </div>
                        </div>

                        <div class="d-flex gap-2 justify-content-end">
                            <button type="button" class="btn btn-secondary" id="btnCancel">
                                <i class="bi bi-x-circle"></i> Cancelar
                            </button>
                            <button type="submit" class="btn btn-primary" id="btnSubmit">
                                <i class="bi bi-save"></i> Guardar Inversión
                            </button>
                        </div>
                    </form>
                </div>
            </div>

            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <span><i class="bi bi-table"></i> Portafolio de Inversiones</span>
                    <div>
                        <input type="text" class="form-control form-control-sm" id="searchTable" placeholder="Buscar..." style="display: inline-block; width: 200px;">
                    </div>
                </div>
                <div class="card-body">
                    <div class="loading-spinner" id="loadingSpinner">
                        <div class="spinner-border text-primary" role="status">
                            <span class="visually-hidden">Cargando...</span>
                        </div>
                        <p class="mt-2">Cargando datos...</p>
                    </div>
                    <div class="table-responsive">
                        <table id="cryptoTable" class="table table-hover table-striped" style="width:100%">
                            <thead>
                                <tr>
                                    <th>Código</th>
                                    <th>Cripto</th>
                                    <th>Símbolo</th>
                                    <th>Precio Compra</th>
                                    <th>Cantidad</th>
                                    <th>Valor Total</th>
                                    <th>Inversor</th>
                                    <th>Plataforma</th>
                                    <th>Fecha Compra</th>
                                    <th>Acciones</th>
                                </tr>
                            </thead>
                            <tbody></tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <div class="modal fade" id="detailModal" tabindex="-1">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title"><i class="bi bi-info-circle"></i> Detalles de la Inversión</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body" id="detailContent"></div>
            </div>
        </div>
    </div>

    <script src="https://code.jquery.com/jquery-3.7.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.4/js/jquery.dataTables.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.4/js/dataTables.bootstrap5.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>