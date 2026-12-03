package br.com.plataforma.crm.cnpj;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP da BrasilAPI (gratuita, sem chave). Só faz a chamada: erros de rede, tempo
 * esgotado e respostas 4xx/5xx sobem como RestClientException para o CnpjServico traduzir.
 */
@Component
public class BrasilApiCliente {

    static final Duration TEMPO_LIMITE = Duration.ofSeconds(3);

    private final RestClient http;

    public BrasilApiCliente(RestClient.Builder construtor,
                            @Value("${crm.brasilapi.url:https://brasilapi.com.br/api/cnpj/v1}") String url) {
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(TEMPO_LIMITE).build());
        fabrica.setReadTimeout(TEMPO_LIMITE);
        this.http = construtor.baseUrl(url).requestFactory(fabrica).build();
    }

    /** CNPJ com 14 dígitos, sem máscara. */
    public DadosReceita consultar(String cnpj) {
        return http.get().uri("/{cnpj}", cnpj).retrieve().body(DadosReceita.class);
    }
}
