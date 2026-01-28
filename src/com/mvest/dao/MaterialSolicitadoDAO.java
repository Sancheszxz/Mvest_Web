package com.mvest.dao;

import com.mvest.model.MaterialSolicitado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaterialSolicitadoDAO {

    public void inserir(MaterialSolicitado ms) throws SQLException {
        String sql = "INSERT INTO materiais_solicitados (solicitacao_ID, material_ID, quantidade_solicitada) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ms.getSolicitacaoId());
            stmt.setInt(2, ms.getMaterialId());
            stmt.setInt(3, ms.getQuantidadeSolicitada());
            stmt.executeUpdate();
            System.out.println("Material solicitado inserido com sucesso!");
        }
    }

    public List<MaterialSolicitado> listarTodos() throws SQLException {
        List<MaterialSolicitado> materiaisSolicitados = new ArrayList<>();
        String sql = "SELECT id, solicitacao_ID, material_ID, quantidade_solicitada FROM materiais_solicitados";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                materiaisSolicitados.add(new MaterialSolicitado(
                    rs.getInt("id"),
                    rs.getInt("solicitacao_ID"),
                    rs.getInt("material_ID"),
                    rs.getInt("quantidade_solicitada")
                ));
            }
        }
        return materiaisSolicitados;
    }
    
    public void inserir(MaterialSolicitado ms, Connection conn) throws SQLException {
        String sql = "INSERT INTO materiais_solicitados (solicitacao_ID, material_ID, quantidade_solicitada) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ms.getSolicitacaoId());
            stmt.setInt(2, ms.getMaterialId());
            stmt.setInt(3, ms.getQuantidadeSolicitada());
            stmt.executeUpdate();
        }
    }
}