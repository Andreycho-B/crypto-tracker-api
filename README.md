
# 🚀 Crypto Tracker - Sistema de Registro de Criptomonedas

Sistema web completo para el registro y seguimiento de inversiones en criptomonedas, integrando la API de CoinGecko para obtener datos en tiempo real.

## 📋 Descripción

Aplicación web Java EE que permite a los usuarios:
- Buscar criptomonedas en tiempo real
- Registrar inversiones con datos actuales del mercado
- Gestionar portafolio de inversiones (CRUD completo)
- Visualizar estadísticas y cambios de precio
- Calcular ganancias/pérdidas automáticamente

## 🛠️ Tecnologías Utilizadas

- **Backend:**
  - Java 8
  - Servlets
  - JDBC
  - Gson (JSON)
  - Maven

- **Frontend:**
  - JSP
  - JavaScript (jQuery)
  - Bootstrap 5
  - DataTables
  - SweetAlert2

- **Base de Datos:**
  - MySQL 8.0

- **API Externa:**
  - CoinGecko API (https://www.coingecko.com/api)


## 🚀 Instalación y Configuración

### Requisitos Previos

- JDK 8 o superior
- Apache Tomcat 9.0
- MySQL 8.0
- NetBeans IDE (o cualquier IDE compatible)
- Maven

### Pasos de Instalación

1. **Clonar o descargar el proyecto**

2. **Crear la base de datos**
```sql
   Ejecutar el script database.sql en MySQL Workbench
```

3. **Configurar la conexión a BD**
   - Abrir `src/main/java/sena/adso/util/DatabaseConnection.java`
   - Ajustar las credenciales si es necesario:
```java
   private static final String URL = "jdbc:mysql://localhost:3306/crypto_tracker_db";
   private static final String USER = "root";
   private static final String PASSWORD = ""; // Tu contraseña
```

4. **Compilar el proyecto**
```bash
   mvn clean install
```

5. **Desplegar en Tomcat**
   - En NetBeans: Click derecho en el proyecto → Run
   - O copiar el WAR generado a la carpeta webapps de Tomcat

6. **Acceder a la aplicación**
```
   http://localhost:8080/CryptoTrackerApi/
```

## 📡 Endpoints de la API

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/crypto?action=getAll` | Listar todos los registros |
| GET | `/crypto?action=getById&id={id}` | Obtener registro por ID |
| GET | `/crypto?action=search&query={q}` | Buscar registros |
| GET | `/crypto?action=searchCoins&query={q}` | Buscar criptomonedas en CoinGecko |
| GET | `/crypto?action=getExternal&coinId={id}` | Obtener datos de CoinGecko |
| POST | `/crypto?action=create` | Crear nuevo registro |
| POST | `/crypto?action=update` | Actualizar registro |
| DELETE | `/crypto?id={id}` | Eliminar registro |

## 💾 Modelo de Datos

### Tabla: crypto_records

- `id` - INT (PK, AUTO_INCREMENT)
- `codigo_registro` - VARCHAR(50) UNIQUE
- `coin_id` - VARCHAR(100)
- `nombre` - VARCHAR(100)
- `simbolo` - VARCHAR(20)
- `precio_actual` - DECIMAL(20,8)
- `precio_compra` - DECIMAL(20,8)
- `cantidad_comprada` - DECIMAL(20,8)
- `valor_total` - DECIMAL(20,8)
- `cambio_24h` - DECIMAL(10,2)
- `cambio_7d` - DECIMAL(10,2)
- `market_cap` - BIGINT
- `volumen_24h` - BIGINT
- `logo_url` - VARCHAR(500)
- `nombre_inversor` - VARCHAR(100)
- `email_inversor` - VARCHAR(100)
- `plataforma` - VARCHAR(100)
- `fecha_compra` - DATE
- `estrategia` - VARCHAR(100)
- `observaciones` - TEXT
- `fecha_registro` - TIMESTAMP

## 🎯 Funcionalidades Principales

### 1. Búsqueda de Criptomonedas
- Búsqueda en tiempo real usando CoinGecko API
- Autocompletado con resultados instantáneos
- Visualización de logos y símbolos

### 2. Registro de Inversiones
- Formulario completo con validaciones
- Cálculo automático de valor total
- Datos actuales del mercado (precio, cambios, market cap)

### 3. Gestión de Portafolio
- Tabla interactiva con DataTables
- Búsqueda y filtrado
- Ordenamiento por columnas
- Paginación

### 4. Operaciones CRUD
- **Crear:** Registrar nuevas inversiones
- **Leer:** Visualizar detalles completos
- **Actualizar:** Modificar registros existentes
- **Eliminar:** Borrar con confirmación

### 5. Análisis de Inversiones
- Cálculo de ganancias/pérdidas
- Porcentaje de rendimiento
- Comparación precio compra vs actual

## 👤 Autor

- **Nombre:** Andrey Rondòn
- **Programa:** Análisis y Desarrollo de Software - SENA
- **Fecha:** Noviembre 2025

## 📄 Licencia

Este proyecto fue desarrollado con fines educativos para el SENA.

## 🙏 Agradecimientos

- API de CoinGecko por proporcionar datos gratuitos de criptomonedas
- SENA por la formación en desarrollo de software