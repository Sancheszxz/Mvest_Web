package com.mvest.model;

public class Material {
    private int id;
    private String nome;
    private int quantidadeEmEstoque;
    private int fornecedorId;

    public Material(int id, String nome, int quantidadeEmEstoque, int fornecedorId) {
        this.id = id;
        this.nome = nome;
        this.quantidadeEmEstoque = quantidadeEmEstoque;
        this.fornecedorId = fornecedorId;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getQuantidadeEmEstoque() { return quantidadeEmEstoque; }
    public void setQuantidadeEmEstoque(int quantidadeEmEstoque) { this.quantidadeEmEstoque = quantidadeEmEstoque; }
    public int getFornecedorId() { return fornecedorId; }
    public void setFornecedorId(int fornecedorId) { this.fornecedorId = fornecedorId; }

    @Override
    public String toString() {
        return this.nome;
    }
}