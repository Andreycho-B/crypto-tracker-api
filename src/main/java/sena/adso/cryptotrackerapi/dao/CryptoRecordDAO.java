/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sena.adso.cryptotrackerapi.dao;

import sena.adso.cryptotrackerapi.model.CryptoRecord;
import sena.adso.cryptotrackerapi.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CryptoRecordDAO {
    
    public List<CryptoRecord> getAll() {
        List<CryptoRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM crypto_records ORDER BY fecha_registro DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                records.add(extractFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return records;
    }
    
    public CryptoRecord getById(int id) {
        String sql = "SELECT * FROM crypto_records WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public CryptoRecord getByCodigoRegistro(String codigoRegistro) {
        String sql = "SELECT * FROM crypto_records WHERE codigo_registro = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, codigoRegistro);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public boolean create(CryptoRecord record) {
        String sql = "INSERT INTO crypto_records (codigo_registro, coin_id, nombre, simbolo, " +
                     "precio_actual, precio_compra, cantidad_comprada, valor_total, cambio_24h, " +
                     "cambio_7d, market_cap, volumen_24h, logo_url, nombre_inversor, email_inversor, " +
                     "plataforma, fecha_compra, estrategia, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            setStatementParameters(pstmt, record);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean update(CryptoRecord record) {
        String sql = "UPDATE crypto_records SET coin_id = ?, nombre = ?, simbolo = ?, " +
                     "precio_actual = ?, precio_compra = ?, cantidad_comprada = ?, valor_total = ?, " +
                     "cambio_24h = ?, cambio_7d = ?, market_cap = ?, volumen_24h = ?, logo_url = ?, " +
                     "nombre_inversor = ?, email_inversor = ?, plataforma = ?, fecha_compra = ?, " +
                     "estrategia = ?, observaciones = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            setStatementParameters(pstmt, record);
            pstmt.setInt(19, record.getId());
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean delete(int id) {
        String sql = "DELETE FROM crypto_records WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<CryptoRecord> search(String query) {
        List<CryptoRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM crypto_records WHERE " +
                     "nombre LIKE ? OR simbolo LIKE ? OR nombre_inversor LIKE ? OR plataforma LIKE ? " +
                     "ORDER BY fecha_registro DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + query + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(extractFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return records;
    }
    
    private void setStatementParameters(PreparedStatement pstmt, CryptoRecord record) throws SQLException {
        pstmt.setString(1, record.getCodigoRegistro());
        pstmt.setString(2, record.getCoinId());
        pstmt.setString(3, record.getNombre());
        pstmt.setString(4, record.getSimbolo());
        pstmt.setBigDecimal(5, record.getPrecioActual());
        pstmt.setBigDecimal(6, record.getPrecioCompra());
        pstmt.setBigDecimal(7, record.getCantidadComprada());
        pstmt.setBigDecimal(8, record.getValorTotal());
        pstmt.setBigDecimal(9, record.getCambio24h());
        pstmt.setBigDecimal(10, record.getCambio7d());
        
        if (record.getMarketCap() != null) {
            pstmt.setLong(11, record.getMarketCap());
        } else {
            pstmt.setNull(11, Types.BIGINT);
        }
        
        if (record.getVolumen24h() != null) {
            pstmt.setLong(12, record.getVolumen24h());
        } else {
            pstmt.setNull(12, Types.BIGINT);
        }
        
        pstmt.setString(13, record.getLogoUrl());
        pstmt.setString(14, record.getNombreInversor());
        pstmt.setString(15, record.getEmailInversor());
        pstmt.setString(16, record.getPlataforma());
        pstmt.setDate(17, Date.valueOf(record.getFechaCompra()));
        pstmt.setString(18, record.getEstrategia());
        pstmt.setString(19, record.getObservaciones());
    }
    
    private CryptoRecord extractFromResultSet(ResultSet rs) throws SQLException {
        CryptoRecord record = new CryptoRecord();
        record.setId(rs.getInt("id"));
        record.setCodigoRegistro(rs.getString("codigo_registro"));
        record.setCoinId(rs.getString("coin_id"));
        record.setNombre(rs.getString("nombre"));
        record.setSimbolo(rs.getString("simbolo"));
        record.setPrecioActual(rs.getBigDecimal("precio_actual"));
        record.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        record.setCantidadComprada(rs.getBigDecimal("cantidad_comprada"));
        record.setValorTotal(rs.getBigDecimal("valor_total"));
        record.setCambio24h(rs.getBigDecimal("cambio_24h"));
        record.setCambio7d(rs.getBigDecimal("cambio_7d"));
        
        long marketCap = rs.getLong("market_cap");
        record.setMarketCap(rs.wasNull() ? null : marketCap);
        
        long volumen = rs.getLong("volumen_24h");
        record.setVolumen24h(rs.wasNull() ? null : volumen);
        
        record.setLogoUrl(rs.getString("logo_url"));
        record.setNombreInversor(rs.getString("nombre_inversor"));
        record.setEmailInversor(rs.getString("email_inversor"));
        record.setPlataforma(rs.getString("plataforma"));
        
        Date fechaCompra = rs.getDate("fecha_compra");
        if (fechaCompra != null) {
            record.setFechaCompra(fechaCompra.toLocalDate());
        }
        
        record.setEstrategia(rs.getString("estrategia"));
        record.setObservaciones(rs.getString("observaciones"));
        
        Timestamp fechaRegistro = rs.getTimestamp("fecha_registro");
        if (fechaRegistro != null) {
            record.setFechaRegistro(fechaRegistro.toLocalDateTime());
        }
        
        return record;
    }
}