package com.mvest.model;

public class Usuario {
    private int id;
    private String nome;
    private String username;
    private String senha;
    private String tipoUsuario;
    
    public Usuario(int id, String nome, String username, String senha, String tipoUsuario) {
        this.id = id;
        this.nome = nome;
        this.username = username;
        this.senha = senha;
        this.tipoUsuario = tipoUsuario;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getSenha() {
        return senha;
    }
    public void setSenha(String senha) {
        this.senha = senha;
    }
    public String getTipoUsuario() {
        return tipoUsuario;
    }
    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }
    public boolean login(String username, String senha) {
        return this.username.equals(username) && this.senha.equals(senha);
    }
    @Override
    public String toString() {
        return "Usuario{" +
               "id=" + id +
               ", nome='" + nome + '\'' +
               ", username='" + username + '\'' +
               ", tipoUsuario='" + tipoUsuario + '\'' +
               '}';
    }
}