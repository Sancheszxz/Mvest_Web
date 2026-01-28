package com.mvest.dao;

import com.mvest.model.Material;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAO {

    public void inserir(Material material) throws SQLException {
        String sql = "INSERT INTO materiais (nome, quantidade_em_estoque, fornecedor_ID) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, material.getNome());
            stmt.setInt(2, material.getQuantidadeEmEstoque());
            stmt.setInt(3, material.getFornecedorId());
            stmt.executeUpdate();
        }
    }

    public List<Material> listarTodos() throws SQLException {
        List<Material> materiais = new ArrayList<>();
        String sql = "SELECT id, nome, quantidade_em_estoque, fornecedor_ID FROM materiais";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                materiais.add(new Material(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getInt("quantidade_em_estoque"),
                    rs.getInt("fornecedor_ID")
                ));
            }
        }
        return materiais;
    }

    public void atualizar(Material material) throws SQLException {
        String sql = "UPDATE materiais SET nome = ?, quantidade_em_estoque = ?, fornecedor_ID = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, material.getNome());
            stmt.setInt(2, material.getQuantidadeEmEstoque());
            stmt.setInt(3, material.getFornecedorId());
            stmt.setInt(4, material.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM materiais WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public Material buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM materiais WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Material(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("quantidade_em_estoque"),
                        rs.getInt("fornecedor_id")
                    );
                }
            }
        }
        return null;
    }

    public void atualizarEstoque(int materialId, int novaQuantidade) throws SQLException {
        String sql = "UPDATE materiais SET quantidade_em_estoque = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, novaQuantidade);
            stmt.setInt(2, materialId);
            stmt.executeUpdate();
        }
    }

    public List<Material> listarBaixoEstoque(int limite) throws SQLException {
        List<Material> materiais = new ArrayList<>();
        String sql = "SELECT * FROM materiais WHERE quantidade_em_estoque < ? ORDER BY quantidade_em_estoque ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limite);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    materiais.add(new Material(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("quantidade_em_estoque"),
                        rs.getInt("fornecedor_ID")
                    ));
                }
            }
        }
        return materiais;
    }
}