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
        

        if (material.getNome() == null || material.getNome().trim().length() < 2) {
            throw new Exception("O nome do material deve ter pelo menos 2 caracteres.");
        }

        
        if (material.getQuantidadeEmEstoque() < 0) {
            throw new Exception("A quantidade em estoque não pode ser negativa.");
        }

        
        if (material.getFornecedorId() <= 0) {
            throw new Exception("É obrigatório selecionar um fornecedor válido.");
        }

        
        if (material.getId() == 0) {
            dao.inserir(material);
        } else {
            
            dao.atualizarEstoque(material.getId(), material.getQuantidadeEmEstoque());
        }
    }

    public void excluir(int id) throws Exception {
        
        dao.excluir(id);
    }

    public List<Material> listarTodos() throws Exception {
        return dao.listarTodos();
    }
    
    
    public int calcularEstoqueFuturo(int estoqueAtual, int quantidadeRetirada) throws IllegalArgumentException {
        if (quantidadeRetirada < 0) {
            throw new IllegalArgumentException("A retirada não pode ser negativa.");
        }
        if (quantidadeRetirada > estoqueAtual) {
            throw new IllegalArgumentException("Estoque insuficiente para esta retirada.");
        }
        return estoqueAtual - quantidadeRetirada;
    }

    public boolean precisaReposicao(int estoqueAtual, int estoqueMinimo) {
        return estoqueAtual <= estoqueMinimo;
    }
}