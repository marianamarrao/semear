package escola.semear.arquitetura.errada.aplicacao;

import escola.semear.arquitetura.errada.aplicacao.porta.Turmas;

public class ConsultarSemAlcance {
    private final Turmas turmas;

    public ConsultarSemAlcance(Turmas turmas) {
        this.turmas = turmas;
    }

    public String executar(long id) {
        return turmas.buscar(id);
    }
}
