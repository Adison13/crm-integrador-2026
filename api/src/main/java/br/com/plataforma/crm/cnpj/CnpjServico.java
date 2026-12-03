package br.com.plataforma.crm.cnpj;

import java.util.Locale;
import java.util.Set;
import java.util.StringJoiner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import br.com.plataforma.crm.api.CampoInvalidoException;
import br.com.plataforma.crm.api.IndisponivelException;
import br.com.plataforma.crm.api.NaoEncontradoException;

/** Consulta o CNPJ na Receita (via BrasilAPI) para pré-preencher o cadastro de empresa. */
@Service
public class CnpjServico {

    static final String INDISPONIVEL = "Consulta à Receita indisponível, preencha manualmente.";

    private static final Logger log = LoggerFactory.getLogger(CnpjServico.class);
    private static final Set<String> MINUSCULAS = Set.of("de", "da", "do", "das", "dos", "e");

    private final BrasilApiCliente cliente;

    public CnpjServico(BrasilApiCliente cliente) {
        this.cliente = cliente;
    }

    public DadosCnpjDto consultar(String cnpjInformado) {
        String cnpj = cnpjInformado == null ? "" : cnpjInformado.replaceAll("\\D", "");
        if (cnpj.length() != 14) {
            throw cnpjInvalido();
        }
        DadosReceita dados;
        try {
            dados = cliente.consultar(cnpj);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new NaoEncontradoException("CNPJ não encontrado na Receita Federal.");
            }
            if (e.getStatusCode().isSameCodeAs(HttpStatus.BAD_REQUEST)) {
                throw cnpjInvalido();
            }
            log.warn("BrasilAPI respondeu {} ao consultar CNPJ", e.getStatusCode());
            throw new IndisponivelException(INDISPONIVEL);
        } catch (RestClientException e) {
            log.warn("Consulta de CNPJ na BrasilAPI falhou: {}", e.getMessage());
            throw new IndisponivelException(INDISPONIVEL);
        }
        if (dados == null) {
            throw new IndisponivelException(INDISPONIVEL);
        }
        return new DadosCnpjDto(
                vazioViraNulo(dados.razaoSocial()),
                vazioViraNulo(dados.nomeFantasia()),
                nomeProprio(dados.municipio()),
                dados.uf() == null || dados.uf().isBlank() ? null : dados.uf().strip().toUpperCase(Locale.ROOT),
                porte(dados.porte()));
    }

    private static CampoInvalidoException cnpjInvalido() {
        return new CampoInvalidoException("cnpj", "CAMPO_INVALIDO", "O CNPJ deve ter 14 dígitos válidos.");
    }

    private static String vazioViraNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

    /** A Receita grava o município em caixa alta: "SAO PAULO" → "Sao Paulo". */
    private static String nomeProprio(String texto) {
        String limpo = vazioViraNulo(texto);
        if (limpo == null) {
            return null;
        }
        String[] palavras = limpo.toLowerCase(Locale.ROOT).split("\\s+");
        StringJoiner nome = new StringJoiner(" ");
        for (int i = 0; i < palavras.length; i++) {
            String p = palavras[i];
            nome.add(i > 0 && MINUSCULAS.contains(p) ? p : Character.toUpperCase(p.charAt(0)) + p.substring(1));
        }
        return nome.toString();
    }

    /**
     * Converte o porte da Receita para as opções da tela (Pequeno, Médio, Grande). Microempresa e
     * EPP são pequenas; "DEMAIS" não diz se é média ou grande, então fica para o usuário escolher.
     */
    static String porte(String porteDaReceita) {
        if (porteDaReceita == null) {
            return null;
        }
        String p = porteDaReceita.strip().toUpperCase(Locale.ROOT);
        if (p.contains("MICRO") || p.contains("PEQUENO") || p.equals("ME") || p.equals("EPP")) {
            return "Pequeno";
        }
        return null;
    }
}
