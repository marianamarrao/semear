package escola.semear.arquitetura;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * Regras de camadas e módulos. Cada regra roda no projeto inteiro e, de novo, nas classes erradas de
 * propósito em {@code arquitetura.errada}, para provar que ela reprova o que deve.
 */
class ArquiteturaTest {

    private static final String ERRADAS = "escola.semear.arquitetura.errada";

    /** Portas que leem dado de turma, matéria ou aluno. Quem as usa precisa passar pela porta de alcance. */
    private static final Set<String> PORTAS_COM_ALCANCE = Set.of("Turmas", "Materias", "Alunos");

    private static final Pattern CLASSE_DE_TESTE = Pattern.compile(".*Test(\\$[^/]*)?\\.class");

    private static final JavaClasses PROJETO = new ClassFileImporter()
            // As classes de teste ficam de fora; o módulo de exemplo, que mora nos testes, entra.
            .withImportOption(local -> !local.contains("/escola/semear/arquitetura/")
                    && !local.matches(CLASSE_DE_TESTE))
            .importPackages("escola.semear");

    private static final JavaClasses ERRADAS_DE_PROPOSITO = new ClassFileImporter().importPackages(ERRADAS);

    static final ArchRule DOMINIO_SO_JAVA = classes().that().resideInAPackage("..dominio..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..", "..dominio..")
            .because("o domínio é Java puro, sem Spring, JPA ou web");

    static final ArchRule APLICACAO_SEM_FRAMEWORK = noClasses().that().resideInAPackage("..aplicacao..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "jakarta.servlet..", "org.hibernate..",
                    "java.sql..", "javax.sql..")
            .because("a aplicação pede o que precisa por portas");

    static final ArchRule APLICACAO_SEM_ADAPTADOR = noClasses().that().resideInAPackage("..aplicacao..")
            .should().dependOnClassesThat().resideInAPackage("..adaptador..")
            .because("a dependência aponta só para dentro");

    static final ArchRule ENTRADA_SEM_SAIDA_NEM_DOMINIO = noClasses().that().resideInAPackage("..adaptador.entrada..")
            .should().dependOnClassesThat().resideInAnyPackage("..adaptador.saida..", "..dominio..")
            .because("o adaptador de entrada só fala com a aplicação");

    static final ArchRule SAIDA_SEM_ENTRADA = noClasses().that().resideInAPackage("..adaptador.saida..")
            .should().dependOnClassesThat().resideInAPackage("..adaptador.entrada..");

    static ArchRule adaptadoresSemOutroModulo(String base) {
        return slices().matching(base + ".(*).adaptador..").should().notDependOnEachOther()
                .because("um módulo usa outro só por caso de uso, nunca pela tabela alheia");
    }

    static final ArchRule CASO_DE_USO_PASSA_PELO_ALCANCE = classes()
            .that().resideInAPackage("..aplicacao..").and().resideOutsideOfPackage("..porta..")
            .and(dependemDeAlgumaPorta(PORTAS_COM_ALCANCE))
            .should(dependerDaPorta("Alcance"))
            .because("quem decide o alcance é uma porta só da aplicação");

    private static final String TRATADOR = "escola.semear.operacao.adaptador.entrada.erro.TratadorDeErros";

    static final ArchRule SO_UM_TRATADOR_MONTA_ERRO = methods().that().areAnnotatedWith(ExceptionHandler.class)
            .should().beDeclaredInClassesThat().haveFullyQualifiedName(TRATADOR)
            .because("só um ponto do código monta a resposta de erro");

    static final ArchRule SO_UM_TRATADOR_GERAL = noClasses().that().doNotHaveFullyQualifiedName(TRATADOR)
            .should().beAnnotatedWith(RestControllerAdvice.class)
            .orShould().beAnnotatedWith(ControllerAdvice.class)
            .because("só um ponto do código monta a resposta de erro");

    @Test
    @DisplayName("O projeto segue as regras de camadas, módulos e alcance")
    void projetoSegueAsRegras() {
        for (ArchRule regra : regras(adaptadoresSemOutroModulo("escola.semear"))) {
            regra.check(PROJETO);
        }
    }

    @Test
    @DisplayName("Spring no domínio reprova")
    void springNoDominio() {
        reprova(DOMINIO_SO_JAVA);
    }

    @Test
    @DisplayName("Persistência ou web na aplicação reprova")
    void frameworkNaAplicacao() {
        reprova(APLICACAO_SEM_FRAMEWORK);
    }

    @Test
    @DisplayName("Aplicação importando adaptador reprova")
    void aplicacaoComAdaptador() {
        reprova(APLICACAO_SEM_ADAPTADOR);
    }

    @Test
    @DisplayName("Adaptador de entrada usando domínio ou adaptador de saída reprova")
    void entradaComDominioOuSaida() {
        reprova(ENTRADA_SEM_SAIDA_NEM_DOMINIO);
    }

    @Test
    @DisplayName("Adaptador de saída usando adaptador de entrada reprova")
    void saidaComEntrada() {
        reprova(SAIDA_SEM_ENTRADA);
    }

    @Test
    @DisplayName("Adaptador usando o adaptador de outro módulo reprova")
    void tabelaDeOutroModulo() {
        reprova(adaptadoresSemOutroModulo(ERRADAS));
    }

    @Test
    @DisplayName("Caso de uso que lê turma sem a porta de alcance reprova")
    void semAlcance() {
        reprova(CASO_DE_USO_PASSA_PELO_ALCANCE);
    }

    @Test
    @DisplayName("Controlador que trata o próprio erro reprova")
    void controladorTrataOProprioErro() {
        reprova(SO_UM_TRATADOR_MONTA_ERRO);
    }

    @Test
    @DisplayName("Segundo tratador geral de erros reprova")
    void segundoTratadorGeral() {
        reprova(SO_UM_TRATADOR_GERAL);
    }

    private static ArchRule[] regras(ArchRule modulos) {
        return new ArchRule[] {DOMINIO_SO_JAVA, APLICACAO_SEM_FRAMEWORK, APLICACAO_SEM_ADAPTADOR,
                ENTRADA_SEM_SAIDA_NEM_DOMINIO, SAIDA_SEM_ENTRADA, modulos, CASO_DE_USO_PASSA_PELO_ALCANCE,
                SO_UM_TRATADOR_MONTA_ERRO, SO_UM_TRATADOR_GERAL};
    }

    private static void reprova(ArchRule regra) {
        assertThatThrownBy(() -> regra.check(ERRADAS_DE_PROPOSITO)).isInstanceOf(AssertionError.class);
    }

    private static DescribedPredicate<JavaClass> dependemDeAlgumaPorta(Set<String> nomes) {
        return DescribedPredicate.describe("dependem de " + nomes, c -> c.getDirectDependenciesFromSelf().stream()
                .anyMatch(d -> nomes.contains(d.getTargetClass().getSimpleName())
                        && d.getTargetClass().getPackageName().endsWith(".aplicacao.porta")));
    }

    private static ArchCondition<JavaClass> dependerDaPorta(String nome) {
        return new ArchCondition<>("depender da porta " + nome) {
            @Override
            public void check(JavaClass c, ConditionEvents eventos) {
                boolean usa = c.getDirectDependenciesFromSelf().stream()
                        .anyMatch(d -> d.getTargetClass().getSimpleName().equals(nome)
                                && d.getTargetClass().getPackageName().endsWith(".aplicacao.porta"));
                if (!usa) {
                    eventos.add(SimpleConditionEvent.violated(c, c.getName() + " não passa pela porta " + nome));
                }
            }
        };
    }
}
