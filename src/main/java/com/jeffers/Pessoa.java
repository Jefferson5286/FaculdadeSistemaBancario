package com.jeffers;

public class Pessoa {
    private final String nome;
    private final String sobrenome;
    private final String cpf;
    private final String saldo;

    public Pessoa(String nome, String sobrenome, String cpf, String saldo) {
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.cpf = cpf;
        this.saldo = saldo;
    }

    public String getNome() {return nome;}
    public String getSobrenome() {return sobrenome;}
    public String getNomeCompleto() {return nome + " " +sobrenome;}
    public String getSaldo() {return saldo;}
    public String getCpf() {return cpf;}
}
