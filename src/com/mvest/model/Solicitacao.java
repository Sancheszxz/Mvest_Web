package com.mvest.model;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Solicitacao {
    private int id;
    private Date dataDaSolicitacao;
    private String escola;
    private String status; 

    public Solicitacao(int id, Date dataDaSolicitacao, String escola, String status) {
        this.id = id;
        this.dataDaSolicitacao = dataDaSolicitacao;
        this.escola = escola;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Date getDataDaSolicitacao() { return dataDaSolicitacao; }
    public void setDataDaSolicitacao(Date dataDaSolicitacao) { this.dataDaSolicitacao = dataDaSolicitacao; }
    public String getEscola() { return escola; }
    public void setEscola(String escola) { this.escola = escola; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        if (this.id == 0) { 
            return this.escola;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return String.format("ID: %d - Escola: %s - Data: %s", 
                this.id, this.escola, sdf.format(this.dataDaSolicitacao));
    }
}