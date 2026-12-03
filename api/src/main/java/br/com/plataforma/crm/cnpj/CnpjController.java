package br.com.plataforma.crm.cnpj;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.plataforma.crm.api.Resposta;

/** Consulta à Receita Federal para pré-preencher a tela Nova Empresa. */
@RestController
@RequestMapping("/api/crm/cnpj")
public class CnpjController {

    private final CnpjServico servico;

    public CnpjController(CnpjServico servico) {
        this.servico = servico;
    }

    @GetMapping("/{cnpj}")
    @PreAuthorize("hasAuthority('crm.empresa.criar')")
    public Resposta<DadosCnpjDto> consultar(@PathVariable String cnpj) {
        return Resposta.ok(servico.consultar(cnpj));
    }
}
