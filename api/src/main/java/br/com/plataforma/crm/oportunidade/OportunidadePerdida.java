package br.com.plataforma.crm.oportunidade;

import java.util.UUID;

/** Evento interno, na mesma transação: não sai para o RabbitMQ. */
public record OportunidadePerdida(UUID oportunidadeId, String motivo, UUID usuarioId) {
}
