package com.mvest.dao;

import com.mvest.model.Solicitacao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SolicitacaoDAO {

    public int inserir(Solicitacao solicitacao, Connection conn) throws SQLException {
        String sql = "INSERT INTO solicitacoes (data_da_solicitacao, escola, status) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setDate(1, new java.sql.Date(solicitacao.getDataDaSolicitacao().getTime()));
            stmt.setString(2, solicitacao.getEscola());
            stmt.setString(3, solicitacao.getStatus());
            
            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("A inserção da solicitação falhou, nenhuma linha afetada.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("A inserção da solicitação falhou, nenhum ID obtido.");
                }
            }
        }
    }

    public List<Solicitacao> listarTodos() throws SQLException {
        List<Solicitacao> solicitacoes = new ArrayList<>();
        String sql = "SELECT id, data_da_solicitacao, escola, status FROM solicitacoes ORDER BY data_da_solicitacao DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                solicitacoes.add(new Solicitacao(
                    rs.getInt("id"),
                    rs.getDate("data_da_solicitacao"),
                    rs.getString("escola"),
                    rs.getString("status")
                ));
            }
        }
        return solicitacoes;
    }

    public List<Solicitacao> listarPendentes() throws SQLException {
        List<Solicitacao> solicitacoes = new ArrayList<>();
        String sql = "SELECT id, data_da_solicitacao, escola, status FROM solicitacoes WHERE status = 'Pendente'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                solicitacoes.add(new Solicitacao(
                    rs.getInt("id"),
                    rs.getDate("data_da_solicitacao"),
                    rs.getString("escola"),
                    rs.getString("status")
                ));
            }
        }
        return solicitacoes;
    }

    public void atualizarStatus(int id, String novoStatus) throws SQLException {
        String sql = "UPDATE solicitacoes SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novoStatus);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    public List<Solicitacao> listarRecentesPorStatus(String status, int limite) throws SQLException {
        List<Solicitacao> solicitacoes = new ArrayList<>();
        String sql = "SELECT * FROM solicitacoes WHERE status = ? ORDER BY data_da_solicitacao DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, limite);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    solicitacoes.add(new Solicitacao(
                        rs.getInt("id"),
                        rs.getDate("data_da_solicitacao"),
                        rs.getString("escola"),
                        rs.getString("status")
                    ));
                }
            }
        }
        return solicitacoes;
    }
}