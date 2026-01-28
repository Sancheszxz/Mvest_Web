package com.mvest.model;

public class MaterialSolicitado {
    private int id;
    private int solicitacaoId;
    private int materialId;
    private int quantidadeSolicitada;
    
    public MaterialSolicitado (int id, int solicitacaoId, int materialId, int quantidadeSolicitada) {
        this.id = id;
        this.solicitacaoId = solicitacaoId;
        this.materialId = materialId;
        this.quantidadeSolicitada = quantidadeSolicitada;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getSolicitacaoId() {
        return solicitacaoId;
    }
    public void setSolicitacaoId(int solicitacaoId) {
        this.solicitacaoId = solicitacaoId;
    }
    public int getMaterialId() {
        return materialId;
    }
    public void setMaterialId(int materialId) {
        this.materialId = materialId;
    }
    public int getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }
    public void setQuantidadeSolicitada(int quantidadeSolicitada) {
        this.quantidadeSolicitada = quantidadeSolicitada;
    }
    @Override
    public String toString() {
        return "MaterialSolicitado{" +
                "id=" + id +
                ", solicitacaoId=" + solicitacaoId +
                ", materialId=" + materialId +
                ", quantidade Solicitada=" + quantidadeSolicitada +
                '}';
    }                    
}