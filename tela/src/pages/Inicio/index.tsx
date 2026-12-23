import { useCallback, useEffect, useRef, useState } from "react";
import { consultarBanco, type EstadoDoBanco } from "../../services/saude";

type Situacao = "carregando" | EstadoDoBanco | "erro";

const TEXTO: Record<Situacao, string> = {
  carregando: "Verificando o banco de dados…",
  ok: "O banco de dados está funcionando.",
  indisponivel: "O banco de dados não está respondendo agora.",
  erro: "Não foi possível falar com o servidor.",
};

export default function Inicio() {
  const [situacao, setSituacao] = useState<Situacao>("carregando");
  const controle = useRef<AbortController | null>(null);

  const verificar = useCallback(() => {
    controle.current?.abort();
    const atual = new AbortController();
    controle.current = atual;
    setSituacao("carregando");
    consultarBanco(atual.signal)
      .then(setSituacao)
      .catch((erro: unknown) => {
        if (!atual.signal.aborted) {
          console.error(erro);
          setSituacao("erro");
        }
      });
  }, []);

  useEffect(() => {
    verificar();
    return () => controle.current?.abort();
  }, [verificar]);

  const podeRepetir = situacao === "erro" || situacao === "indisponivel";

  return (
    <main style={{ fontFamily: "system-ui, sans-serif", maxWidth: "40rem", margin: "0 auto", padding: "1.5rem" }}>
      <h1>Semear</h1>
      <p role="status" aria-live="polite">
        {TEXTO[situacao]}
      </p>
      {podeRepetir && (
        <button type="button" onClick={verificar}>
          Tentar de novo
        </button>
      )}
    </main>
  );
}
