package br.com.plataforma.crm.cnpj;

/** Dados da Receita já no formato do cadastro de empresa; o usuário pode alterar antes de salvar. */
public record DadosCnpjDto(String razaoSocial, String nomeFantasia, String cidade, String estado, String porte) {
}
