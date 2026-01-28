package com.mvest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoEstoqueDAO {

    public void inserir(int materialId, int quantidade, String tipo, Integer solicitacaoId, Integer usuarioId) throws SQLException {
        String sql = "INSERT INTO movimentacoes_estoque (material_id, quantidade, tipo_movimentacao, solicitacao_id, usuario_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, materialId);
            stmt.setInt(2, quantidade);
            stmt.setString(3, tipo);
            
            if (solicitacaoId != null) stmt.setInt(4, solicitacaoId); else stmt.setNull(4, java.sql.Types.INTEGER);
            if (usuarioId != null) stmt.setInt(5, usuarioId); else stmt.setNull(5, java.sql.Types.INTEGER);
            
            stmt.executeUpdate();
        }
    }

    public List<String> listarRecentesFormatado(int limite) throws SQLException {
        List<String> movimentacoes = new ArrayList<>();
        String sql = "SELECT m.nome, me.quantidade, me.tipo_movimentacao, me.data_movimentacao " +
                     "FROM movimentacoes_estoque me " +
                     "JOIN materiais m ON me.material_id = m.id " +
                     "ORDER BY me.data_movimentacao DESC LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limite);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String linha = String.format("- %s: %s %dx (%s)",
                            rs.getString("tipo_movimentacao"),
                            rs.getString("nome"),
                            rs.getInt("quantidade"),
                            rs.getTimestamp("data_movimentacao").toLocalDateTime().toLocalDate().toString()
                    );
                    movimentacoes.add(linha);
                }
            }
        }
        return movimentacoes;
    }
    
    public List<String> listarUltimosFornecimentos() throws SQLException {
        List<String> fornecimentos = new ArrayList<>();
        String sql = "SELECT f.nome AS fornecedor_nome, m.nome AS material_nome, me.data_movimentacao " +
                    "FROM movimentacoes_estoque me " +
                    "JOIN materiais m ON me.material_id = m.id " +
                    "JOIN fornecedores f ON m.fornecedor_id = f.id " +
                    "WHERE me.tipo_movimentacao = 'ENTRADA' AND me.data_movimentacao IN (" +
                    "    SELECT MAX(me2.data_movimentacao) " +
                    "    FROM movimentacoes_estoque me2 " +
                    "    JOIN materiais m2 ON me2.material_id = m2.id " +
                    "    WHERE me2.tipo_movimentacao = 'ENTRADA' " +
                    "    GROUP BY m2.fornecedor_id" +
                    ") ORDER BY me.data_movimentacao DESC";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String linha = String.format("- %s: %s (em %s)",
                        rs.getString("fornecedor_nome"),
                        rs.getString("material_nome"),
                        rs.getTimestamp("data_movimentacao").toLocalDateTime().toLocalDate().toString()
                );
                fornecimentos.add(linha);
            }
        }
        return fornecimentos;
    }  
}