package escola.semear.exemplo.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import escola.semear.exemplo.adaptador.saida.AlcanceEmMemoria;
import escola.semear.exemplo.adaptador.saida.TurmasEmMemoria;
import escola.semear.exemplo.aplicacao.ConsultarTurma;

/** Liga as partes do módulo de exemplo: a aplicação não conhece o Spring. */
@Configuration
public class ExemploConfiguracao {

    @Bean
    ConsultarTurma consultarTurmaExemplo() {
        return new ConsultarTurma(new AlcanceEmMemoria(), new TurmasEmMemoria());
    }
}
