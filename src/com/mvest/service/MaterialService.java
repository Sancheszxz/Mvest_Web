package com.mvest.service;

import com.mvest.dao.MaterialDAO;
import com.mvest.model.Material;
import java.util.List;

public class MaterialService {
    
    private MaterialDAO dao;

    public MaterialService() {
        this.dao = new MaterialDAO();
    }

    public void salvar(Material material) throws Exception {
        // --- REGRAS DE NEGÓCIO (Aqui é o lugar delas!) ---
        
        // 1. Validação de Nome
        if (material.getNome() == null || material.getNome().trim().length() < 2) {
            throw new Exception("O nome do material deve ter pelo menos 2 caracteres.");
        }

        // 2. Validação de Estoque
        if (material.getQuantidadeEmEstoque() < 0) {
            throw new Exception("A quantidade em estoque não pode ser negativa.");
        }

        // 3. Validação de Fornecedor
        if (material.getFornecedorId() <= 0) {
            throw new Exception("É obrigatório selecionar um fornecedor válido.");
        }

        // --- PERSISTÊNCIA ---
        // O Service decide se é uma Inserção (Novo) ou Atualização (Edição)
        if (material.getId() == 0) {
            dao.inserir(material);
        } else {
            // Nota: Se o seu DAO original não tiver um método 'atualizar' completo, 
            // você pode usar o atualizarEstoque ou criar um novo método no DAO.
            // Assumindo que você criou/tem um método atualizar genérico:
            // dao.atualizar(material); 
            
            // Caso só tenha o atualizarEstoque no DAO atual:
            dao.atualizarEstoque(material.getId(), material.getQuantidadeEmEstoque());
        }
    }

    public void excluir(int id) throws Exception {
        // Poderia ter uma regra: "Não excluir material se tiver solicitações vinculadas"
        dao.excluir(id);
    }

    public List<Material> listarTodos() throws Exception {
        return dao.listarTodos();
    }
}