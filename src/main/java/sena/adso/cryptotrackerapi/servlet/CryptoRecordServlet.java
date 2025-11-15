/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package sena.adso.cryptotrackerapi.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import sena.adso.cryptotrackerapi.dao.CryptoRecordDAO;
import sena.adso.cryptotrackerapi.model.CryptoRecord;
import sena.adso.cryptotrackerapi.util.LocalDateAdapter;
import sena.adso.cryptotrackerapi.util.LocalDateTimeAdapter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet(name = "CryptoRecordServlet", urlPatterns = {"/crypto"})
public class CryptoRecordServlet extends HttpServlet {

    private CryptoRecordDAO dao;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        dao = new CryptoRecordDAO();
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        String action = request.getParameter("action");
        
        try {
            if (action == null) {
                action = "getAll";
            }
            
            switch (action) {
                case "getAll":
                    handleGetAll(out);
                    break;
                case "getById":
                    handleGetById(request, out);
                    break;
                case "search":
                    handleSearch(request, out);
                    break;
                case "getExternal":
                    handleGetExternal(request, out);
                    break;
                case "searchCoins":
                    handleSearchCoins(request, out);
                    break;
                default:
                    sendError(out, "Acción no válida");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(out, "Error en el servidor: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        String action = request.getParameter("action");
        
        try {
            if ("create".equals(action)) {
                handleCreate(request, out);
            } else if ("update".equals(action)) {
                handleUpdate(request, out);
            } else {
                sendError(out, "Acción no válida");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(out, "Error en el servidor: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                sendError(out, "ID no proporcionado");
                return;
            }
            
            int id = Integer.parseInt(idParam);
            boolean deleted = dao.delete(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", deleted);
            result.put("message", deleted ? "Registro eliminado exitosamente" : "No se pudo eliminar el registro");
            
            out.print(gson.toJson(result));
            
        } catch (NumberFormatException e) {
            sendError(out, "ID inválido");
        } catch (Exception e) {
            e.printStackTrace();
            sendError(out, "Error al eliminar: " + e.getMessage());
        }
    }

    private void handleGetAll(PrintWriter out) {
        List<CryptoRecord> records = dao.getAll();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", records);
        out.print(gson.toJson(result));
    }

    private void handleGetById(HttpServletRequest request, PrintWriter out) {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            sendError(out, "ID no proporcionado");
            return;
        }
        
        try {
            int id = Integer.parseInt(idParam);
            CryptoRecord record = dao.getById(id);
            
            Map<String, Object> result = new HashMap<>();
            if (record != null) {
                result.put("success", true);
                result.put("data", record);
            } else {
                result.put("success", false);
                result.put("message", "Registro no encontrado");
            }
            out.print(gson.toJson(result));
            
        } catch (NumberFormatException e) {
            sendError(out, "ID inválido");
        }
    }

    private void handleSearch(HttpServletRequest request, PrintWriter out) {
        String query = request.getParameter("query");
        if (query == null || query.trim().isEmpty()) {
            handleGetAll(out);
            return;
        }
        
        List<CryptoRecord> records = dao.search(query);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", records);
        out.print(gson.toJson(result));
    }

    private void handleGetExternal(HttpServletRequest request, PrintWriter out) throws IOException {
        String coinId = request.getParameter("coinId");
        if (coinId == null || coinId.trim().isEmpty()) {
            sendError(out, "coinId no proporcionado");
            return;
        }
        
        String apiUrl = "https://api.coingecko.com/api/v3/coins/" + coinId + 
                       "?localization=false&tickers=false&market_data=true&community_data=false&developer_data=false";
        
        try {
            String jsonResponse = makeHttpRequest(apiUrl);
            JsonObject coinData = JsonParser.parseString(jsonResponse).getAsJsonObject();
            
            JsonObject simplifiedData = new JsonObject();
            simplifiedData.addProperty("id", coinData.get("id").getAsString());
            simplifiedData.addProperty("name", coinData.get("name").getAsString());
            simplifiedData.addProperty("symbol", coinData.get("symbol").getAsString().toUpperCase());
            
            if (coinData.has("image") && coinData.get("image").isJsonObject()) {
                simplifiedData.addProperty("image", coinData.getAsJsonObject("image").get("large").getAsString());
            }
            
            if (coinData.has("market_data") && coinData.get("market_data").isJsonObject()) {
                JsonObject marketData = coinData.getAsJsonObject("market_data");
                
                if (marketData.has("current_price") && marketData.getAsJsonObject("current_price").has("usd")) {
                    simplifiedData.addProperty("current_price", marketData.getAsJsonObject("current_price").get("usd").getAsDouble());
                }
                
                if (marketData.has("price_change_percentage_24h")) {
                    simplifiedData.addProperty("price_change_24h", marketData.get("price_change_percentage_24h").getAsDouble());
                }
                
                if (marketData.has("price_change_percentage_7d")) {
                    simplifiedData.addProperty("price_change_7d", marketData.get("price_change_percentage_7d").getAsDouble());
                }
                
                if (marketData.has("market_cap") && marketData.getAsJsonObject("market_cap").has("usd")) {
                    simplifiedData.addProperty("market_cap", marketData.getAsJsonObject("market_cap").get("usd").getAsLong());
                }
                
                if (marketData.has("total_volume") && marketData.getAsJsonObject("total_volume").has("usd")) {
                    simplifiedData.addProperty("total_volume", marketData.getAsJsonObject("total_volume").get("usd").getAsLong());
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", simplifiedData);
            out.print(gson.toJson(result));
            
        } catch (Exception e) {
            e.printStackTrace();
            sendError(out, "Error al consultar CoinGecko API: " + e.getMessage());
        }
    }

    private void handleSearchCoins(HttpServletRequest request, PrintWriter out) throws IOException {
        String query = request.getParameter("query");
        if (query == null || query.trim().isEmpty()) {
            sendError(out, "Query no proporcionado");
            return;
        }
        
        String apiUrl = "https://api.coingecko.com/api/v3/search?query=" + query;
        
        try {
            String jsonResponse = makeHttpRequest(apiUrl);
            JsonObject searchData = JsonParser.parseString(jsonResponse).getAsJsonObject();
            
            JsonArray coins = searchData.getAsJsonArray("coins");
            JsonArray simplifiedCoins = new JsonArray();
            
            int limit = Math.min(coins.size(), 10);
            for (int i = 0; i < limit; i++) {
                JsonObject coin = coins.get(i).getAsJsonObject();
                JsonObject simplified = new JsonObject();
                simplified.addProperty("id", coin.get("id").getAsString());
                simplified.addProperty("name", coin.get("name").getAsString());
                simplified.addProperty("symbol", coin.get("symbol").getAsString().toUpperCase());
                if (coin.has("large")) {
                    simplified.addProperty("image", coin.get("large").getAsString());
                }
                simplifiedCoins.add(simplified);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", simplifiedCoins);
            out.print(gson.toJson(result));
            
        } catch (Exception e) {
            e.printStackTrace();
            sendError(out, "Error al buscar criptomonedas: " + e.getMessage());
        }
    }

    private void handleCreate(HttpServletRequest request, PrintWriter out) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        
        JsonObject jsonData = JsonParser.parseString(sb.toString()).getAsJsonObject();
        
        CryptoRecord record = new CryptoRecord();
        record.setCodigoRegistro("CRYPTO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        record.setCoinId(jsonData.get("coinId").getAsString());
        record.setNombre(jsonData.get("nombre").getAsString());
        record.setSimbolo(jsonData.get("simbolo").getAsString());
        record.setPrecioActual(new BigDecimal(jsonData.get("precioActual").getAsString()));
        record.setPrecioCompra(new BigDecimal(jsonData.get("precioCompra").getAsString()));
        record.setCantidadComprada(new BigDecimal(jsonData.get("cantidadComprada").getAsString()));
        
        BigDecimal valorTotal = record.getPrecioCompra().multiply(record.getCantidadComprada());
        record.setValorTotal(valorTotal);
        
        if (jsonData.has("cambio24h") && !jsonData.get("cambio24h").isJsonNull()) {
            record.setCambio24h(new BigDecimal(jsonData.get("cambio24h").getAsString()));
        }
        
        if (jsonData.has("cambio7d") && !jsonData.get("cambio7d").isJsonNull()) {
            record.setCambio7d(new BigDecimal(jsonData.get("cambio7d").getAsString()));
        }
        
        if (jsonData.has("marketCap") && !jsonData.get("marketCap").isJsonNull()) {
            record.setMarketCap(jsonData.get("marketCap").getAsLong());
        }
        
        if (jsonData.has("volumen24h") && !jsonData.get("volumen24h").isJsonNull()) {
            record.setVolumen24h(jsonData.get("volumen24h").getAsLong());
        }
        
        if (jsonData.has("logoUrl") && !jsonData.get("logoUrl").isJsonNull()) {
            record.setLogoUrl(jsonData.get("logoUrl").getAsString());
        }
        
        record.setNombreInversor(jsonData.get("nombreInversor").getAsString());
        record.setEmailInversor(jsonData.get("emailInversor").getAsString());
        record.setPlataforma(jsonData.get("plataforma").getAsString());
        record.setFechaCompra(LocalDate.parse(jsonData.get("fechaCompra").getAsString()));
        record.setEstrategia(jsonData.get("estrategia").getAsString());
        
        if (jsonData.has("observaciones") && !jsonData.get("observaciones").isJsonNull()) {
            record.setObservaciones(jsonData.get("observaciones").getAsString());
        }
        
        boolean created = dao.create(record);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", created);
        result.put("message", created ? "Registro creado exitosamente" : "Error al crear registro");
        if (created) {
            result.put("codigoRegistro", record.getCodigoRegistro());
        }
        
        out.print(gson.toJson(result));
    }

    private void handleUpdate(HttpServletRequest request, PrintWriter out) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        
        JsonObject jsonData = JsonParser.parseString(sb.toString()).getAsJsonObject();
        
        CryptoRecord record = new CryptoRecord();
        record.setId(jsonData.get("id").getAsInt());
        record.setCodigoRegistro(jsonData.get("codigoRegistro").getAsString());
        record.setCoinId(jsonData.get("coinId").getAsString());
        record.setNombre(jsonData.get("nombre").getAsString());
        record.setSimbolo(jsonData.get("simbolo").getAsString());
        record.setPrecioActual(new BigDecimal(jsonData.get("precioActual").getAsString()));
        record.setPrecioCompra(new BigDecimal(jsonData.get("precioCompra").getAsString()));
        record.setCantidadComprada(new BigDecimal(jsonData.get("cantidadComprada").getAsString()));
        
        BigDecimal valorTotal = record.getPrecioCompra().multiply(record.getCantidadComprada());
        record.setValorTotal(valorTotal);
        
        if (jsonData.has("cambio24h") && !jsonData.get("cambio24h").isJsonNull()) {
            record.setCambio24h(new BigDecimal(jsonData.get("cambio24h").getAsString()));
        }
        
        if (jsonData.has("cambio7d") && !jsonData.get("cambio7d").isJsonNull()) {
            record.setCambio7d(new BigDecimal(jsonData.get("cambio7d").getAsString()));
        }
        
        if (jsonData.has("marketCap") && !jsonData.get("marketCap").isJsonNull()) {
            record.setMarketCap(jsonData.get("marketCap").getAsLong());
        }
        
        if (jsonData.has("volumen24h") && !jsonData.get("volumen24h").isJsonNull()) {
            record.setVolumen24h(jsonData.get("volumen24h").getAsLong());
        }
        
        if (jsonData.has("logoUrl") && !jsonData.get("logoUrl").isJsonNull()) {
            record.setLogoUrl(jsonData.get("logoUrl").getAsString());
        }
        
        record.setNombreInversor(jsonData.get("nombreInversor").getAsString());
        record.setEmailInversor(jsonData.get("emailInversor").getAsString());
        record.setPlataforma(jsonData.get("plataforma").getAsString());
        record.setFechaCompra(LocalDate.parse(jsonData.get("fechaCompra").getAsString()));
        record.setEstrategia(jsonData.get("estrategia").getAsString());
        
        if (jsonData.has("observaciones") && !jsonData.get("observaciones").isJsonNull()) {
            record.setObservaciones(jsonData.get("observaciones").getAsString());
        }
        
        boolean updated = dao.update(record);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", updated);
        result.put("message", updated ? "Registro actualizado exitosamente" : "Error al actualizar registro");
        
        out.print(gson.toJson(result));
    }

    private String makeHttpRequest(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("HTTP Error: " + responseCode);
        }
        
        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        
        while ((line = br.readLine()) != null) {
            response.append(line);
        }
        br.close();
        conn.disconnect();
        
        return response.toString();
    }

    private void sendError(PrintWriter out, String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("message", message);
        out.print(gson.toJson(error));
    }
}