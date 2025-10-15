package com.jeffers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Service {

    private static final File arquivo = new File("arquivo.json");
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final List<Pessoa> pessoas;

    public Service() {
        this.pessoas = lerArquivo();
    }

    // Ler arquivo JSON (ou criar lista vazia se não existir)
    private List<Pessoa> lerArquivo() {
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }

        try (FileReader reader = new FileReader(arquivo)) {
            Type tipoLista = new TypeToken<List<Pessoa>>(){}.getType();
            List<Pessoa> lista = gson.fromJson(reader, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace(System.out);
            return new ArrayList<>();
        }
    }

    // Salvar arquivo JSON
    private void salvarArquivo() {
        try (FileWriter writer = new FileWriter(arquivo)) {
            gson.toJson(pessoas, writer);
        } catch (IOException e) {
            e.printStackTrace(System.out);
        }
    }

    // Criar nova pessoa
    public void criarPessoa(String nome, String sobrenome, String cpf, String saldo) {
        Pessoa p = new Pessoa(nome, sobrenome, cpf, saldo);
        pessoas.add(p);
        salvarArquivo();
    }

    // Buscar pessoa pelo CPF
    public Pessoa pegarPessoa(String cpf) {
        return pessoas.stream()
                .filter(p -> p.getCpf().equals(cpf))
                .findFirst()
                .orElse(null);
    }

    // Depositar via CPF
    public boolean depositar(String cpf, double valor) {
        Pessoa p = pegarPessoa(cpf);
        if (p == null) return false;

        double saldoAtual = Double.parseDouble(p.getSaldo());
        double novoSaldo = saldoAtual + valor;

        // Substituir pessoa com novo saldo
        pessoas.remove(p);
        pessoas.add(new Pessoa(p.getNome(), p.getSobrenome(), p.getCpf(), String.valueOf(novoSaldo)));
        salvarArquivo();
        return true;
    }

    // Sacar via CPF
    public boolean sacar(String cpf, double valor) {
        Pessoa p = pegarPessoa(cpf);
        if (p == null) return false;

        double saldoAtual = Double.parseDouble(p.getSaldo());
        if (saldoAtual < valor) return false; // saldo insuficiente

        double novoSaldo = saldoAtual - valor;

        pessoas.remove(p);
        pessoas.add(new Pessoa(p.getNome(), p.getSobrenome(), p.getCpf(), String.valueOf(novoSaldo)));
        salvarArquivo();
        return true;
    }
}
