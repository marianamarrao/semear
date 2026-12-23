package escola.semear.configuracao;

import java.time.Clock;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import escola.semear.operacao.adaptador.saida.VerificadorDoBancoJdbc;
import escola.semear.operacao.aplicacao.ConsultarSaudeDoBanco;
import escola.semear.operacao.aplicacao.porta.VerificadorDoBanco;

/** Liga as partes do módulo operacao: a aplicação não conhece o Spring (ADR-008). */
@Configuration
public class OperacaoConfiguracao {

    @Bean
    VerificadorDoBanco verificadorDoBanco(DataSource dataSource) {
        return new VerificadorDoBancoJdbc(dataSource);
    }

    @Bean
    ConsultarSaudeDoBanco consultarSaudeDoBanco(VerificadorDoBanco verificador) {
        return new ConsultarSaudeDoBanco(verificador, Clock.systemUTC(), ConsultarSaudeDoBanco.VALIDADE_PADRAO);
    }
}
