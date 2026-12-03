package br.com.plataforma.crm.api;

/** Serviço externo fora do ar ou lento demais; responde 503 com a mensagem para o usuário. */
public class IndisponivelException extends RuntimeException {

    public IndisponivelException(String mensagem) {
        super(mensagem);
    }
}
