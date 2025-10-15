package com.jeffers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@SpringBootApplication
@Controller
public class Main {
    private final Service service = new Service();

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    // Tela de login
    @GetMapping("/")
    public String loginPage() {
        return "login";
    }

    // Login via CPF
    @PostMapping("/dashboard")
    public String entrarPage(@RequestParam("cpf") String cpf, Model model) {
        Pessoa pessoa = service.pegarPessoa(cpf);

        if (pessoa == null) {
            model.addAttribute("mensagemErro", "Pessoa com o CPF " + cpf + " não foi encontrada.");
            return "login";
        }

        model.addAttribute("cpf", pessoa.getCpf());
        model.addAttribute("nomeCompleto", pessoa.getNomeCompleto());
        model.addAttribute("saldo", pessoa.getSaldo());
        return "dashboard";
    }

    // Rota para saque
    @PostMapping("/sacar")
    public String sacar(
        @RequestParam("cpf") String cpf,
        @RequestParam("valor") double valor,
        Model model
    ) {
        boolean sucesso = service.sacar(cpf, valor);

        Pessoa pessoa = service.pegarPessoa(cpf);
        model.addAttribute("cpf", cpf);
        model.addAttribute("nomeCompleto", pessoa != null ? pessoa.getNomeCompleto() : "");
        model.addAttribute("saldo", pessoa != null ? pessoa.getSaldo() : "");
        model.addAttribute("mensagem", sucesso ? "Saque realizado com sucesso!" : "Saldo insuficiente!");

        return "dashboard";
    }

    // Rota para depósito
    @PostMapping("/depositar")
    public String depositar(
        @RequestParam("cpf") String cpf,
        @RequestParam("valor") double valor,
        Model model
    ) {

        boolean sucesso = service.depositar(cpf, valor);

        Pessoa pessoa = service.pegarPessoa(cpf);
        model.addAttribute("cpf", cpf);
        model.addAttribute("nomeCompleto", pessoa != null ? pessoa.getNomeCompleto() : "");
        model.addAttribute("saldo", pessoa != null ? pessoa.getSaldo() : "");
        model.addAttribute("mensagem", sucesso ? "Depósito realizado com sucesso!" : "Erro ao depositar!");

        return "dashboard";
    }

        // Mostrar formulário de cadastro
    @GetMapping("/cadastrar")
    public String mostrarCadastro() {
        return "cadastrar";
    }

    // Processar cadastro
    @PostMapping("/cadastrar")
    public String cadastrarPessoa(
        @RequestParam("nome") String nome,
        @RequestParam("sobrenome") String sobrenome,
        @RequestParam("cpf") String cpf,
        @RequestParam("saldo") String saldo,
        Model model
    ) {
        // Checar se CPF já existe
        if (service.pegarPessoa(cpf) != null) {
            model.addAttribute("mensagemErro", "CPF já cadastrado!");
            return "cadastrar";
        }

        // Criar pessoa
        service.criarPessoa(nome, sobrenome, cpf, saldo);

        // Redirecionar para dashboard
        Pessoa pessoa = service.pegarPessoa(cpf);
        model.addAttribute("cpf", pessoa.getCpf());
        model.addAttribute("nomeCompleto", pessoa.getNomeCompleto());
        model.addAttribute("saldo", pessoa.getSaldo());

        return "dashboard";
    }

}
