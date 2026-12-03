package br.com.plataforma.crm;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.http.HttpTimeoutException;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import br.com.plataforma.crm.cnpj.BrasilApiCliente;
import br.com.plataforma.crm.cnpj.DadosReceita;

/** Consulta de CNPJ na Receita. A BrasilAPI é simulada: nenhum teste sai para a internet. */
class CnpjTest extends BaseIntegracao {

    private static final String CNPJ = "12345678000190";
    private static final String INDISPONIVEL = "Consulta à Receita indisponível, preencha manualmente.";

    @MockitoBean
    BrasilApiCliente brasilApi;

    private final UUID tenant = UUID.randomUUID();

    @Test
    void devolveOsDadosDaReceitaNoFormatoDoCadastro() throws Exception {
        when(brasilApi.consultar(CNPJ)).thenReturn(new DadosReceita(
                "CONSTRUTORA HORIZONTE LTDA", "HORIZONTE", "APARECIDA DE GOIANIA", "go", "MICRO EMPRESA"));

        mvc.perform(get("/api/crm/cnpj/" + CNPJ).with(usuario(tenant, "crm.empresa.criar")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.razaoSocial").value("CONSTRUTORA HORIZONTE LTDA"))
                .andExpect(jsonPath("$.data.nomeFantasia").value("HORIZONTE"))
                .andExpect(jsonPath("$.data.cidade").value("Aparecida de Goiania"))
                .andExpect(jsonPath("$.data.estado").value("GO"))
                .andExpect(jsonPath("$.data.porte").value("Pequeno"));
    }

    @Test
    void camposVaziosDaReceitaVoltamNulos() throws Exception {
        when(brasilApi.consultar(CNPJ)).thenReturn(new DadosReceita("EMPRESA X SA", "", "GOIANIA", "GO", "DEMAIS"));

        mvc.perform(get("/api/crm/cnpj/" + CNPJ).with(usuario(tenant, "crm.empresa.criar")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nomeFantasia").doesNotExist())
                .andExpect(jsonPath("$.data.porte").doesNotExist());
    }

    @Test
    void cnpjSemQuatorzeDigitosResponde400() throws Exception {
        mvc.perform(get("/api/crm/cnpj/1234567800019").with(usuario(tenant, "crm.empresa.criar")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors[0].campo").value("cnpj"));
        verify(brasilApi, never()).consultar(any());
    }

    @Test
    void cnpjQueAReceitaNaoConheceResponde404() throws Exception {
        when(brasilApi.consultar(CNPJ)).thenThrow(HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        mvc.perform(get("/api/crm/cnpj/" + CNPJ).with(usuario(tenant, "crm.empresa.criar")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void brasilApiLentaResponde503() throws Exception {
        when(brasilApi.consultar(CNPJ)).thenThrow(
                new ResourceAccessException("timeout", new HttpTimeoutException("request timed out")));

        mvc.perform(get("/api/crm/cnpj/" + CNPJ).with(usuario(tenant, "crm.empresa.criar")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(INDISPONIVEL));
    }

    @Test
    void brasilApiForaDoArResponde503() throws Exception {
        when(brasilApi.consultar(CNPJ)).thenThrow(HttpServerErrorException.create(
                HttpStatus.BAD_GATEWAY, "Bad Gateway", null, null, null));

        mvc.perform(get("/api/crm/cnpj/" + CNPJ).with(usuario(tenant, "crm.empresa.criar")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(INDISPONIVEL));
    }

    @Test
    void cadastroManualContinuaComAReceitaForaDoAr() throws Exception {
        when(brasilApi.consultar(any())).thenThrow(new ResourceAccessException("Connection refused"));

        mvc.perform(post("/api/crm/empresas")
                        .with(usuario(tenant, "crm.empresa.criar"))
                        .contentType("application/json")
                        .content("{\"razaoSocial\":\"Cadastro Manual Ltda\",\"cnpj\":\"" + CNPJ + "\","
                                + "\"origem\":\"crm\",\"origemModuloId\":\"cadastro-manual\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void semPermissaoDeCriarEmpresaResponde403() throws Exception {
        mvc.perform(get("/api/crm/cnpj/" + CNPJ).with(usuario(tenant, "crm.empresa.ver")))
                .andExpect(status().isForbidden());
        verify(brasilApi, never()).consultar(any());
    }
}
