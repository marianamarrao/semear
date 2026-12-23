package escola.semear;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import escola.semear.configuracao.VariaveisDeAmbiente;

@SpringBootApplication
public class SemearApplication {

    public static void main(String[] args) {
        VariaveisDeAmbiente.exigir(System.getenv());
        SpringApplication.run(SemearApplication.class, args);
    }
}
