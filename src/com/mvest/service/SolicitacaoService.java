package com.mvest.service;

import com.mvest.dao.DatabaseConnection;
import com.mvest.dao.MaterialSolicitadoDAO;
import com.mvest.dao.SolicitacaoDAO;
import com.mvest.model.Material;
import com.mvest.model.MaterialSolicitado;
import com.mvest.model.Solicitacao;
import java.sql.Connection;
import java.util.Map;

public class SolicitacaoService {
    
    private SolicitacaoDAO solicitacaoDAO;
    private MaterialSolicitadoDAO itemDAO;

    public SolicitacaoService() {
        this.solicitacaoDAO = new SolicitacaoDAO();
        this.itemDAO = new MaterialSolicitadoDAO();
    }

    public void registrarSolicitacao(Solicitacao solicitacao, Map<Material, Integer> itens) throws Exception {
        // Validação de Regra de Negócio
        if (solicitacao.getEscola() == null || solicitacao.getEscola().isEmpty()) {
            throw new Exception("O nome da escola é obrigatório.");
        }
        if (itens.isEmpty()) {
            throw new Exception("A solicitação deve conter pelo menos um material.");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Inicia Transação

            // 1. Salva a Solicitação (Cabeçalho)
            int idSolicitacao = solicitacaoDAO.inserir(solicitacao, conn);

            // 2. Salva os Itens
            for (Map.Entry<Material, Integer> entry : itens.entrySet()) {
                Material material = entry.getKey();
                int quantidade = entry.getValue();
                
                MaterialSolicitado ms = new MaterialSolicitado(0, idSolicitacao, material.getId(), quantidade);
                itemDAO.inserir(ms, conn);
            }

            conn.commit(); // Confirma tudo se não houve erro
            
        } catch (Exception e) {
            if (conn != null) {
                conn.rollback(); // Desfaz tudo se houver erro
            }
            throw new Exception("Erro ao processar solicitação: " + e.getMessage());
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}