package br.com.plataforma.crm.atividade;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import br.com.plataforma.crm.oportunidade.OportunidadePerdida;

/** O motivo da perda entra na biblioteca de objeções (RF-CRM-04). */
@Component
class ObjecaoDaPerda {

    private final ObjecaoRepositorio objecoes;

    ObjecaoDaPerda(ObjecaoRepositorio objecoes) {
        this.objecoes = objecoes;
    }

    @EventListener
    void registrar(OportunidadePerdida perda) {
        objecoes.save(Objecao.nova(perda.oportunidadeId(), null, perda.motivo(), perda.usuarioId()));
    }
}
