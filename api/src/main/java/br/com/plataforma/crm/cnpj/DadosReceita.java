package br.com.plataforma.crm.cnpj;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** O pedaço da resposta da BrasilAPI (/api/cnpj/v1/{cnpj}) que o CRM usa. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DadosReceita(
        @JsonProperty("razao_social") String razaoSocial,
        @JsonProperty("nome_fantasia") String nomeFantasia,
        @JsonProperty("municipio") String municipio,
        @JsonProperty("uf") String uf,
        @JsonProperty("porte") String porte) {
}
