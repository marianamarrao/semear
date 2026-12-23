// Única camada que chama a API (spec 015, telas.md).

export type EstadoDoBanco = "ok" | "indisponivel";

export async function consultarBanco(sinal?: AbortSignal): Promise<EstadoDoBanco> {
  const resposta = await fetch("/health/banco", { signal: sinal, headers: { Accept: "application/json" } });
  if (resposta.status === 503) {
    return "indisponivel";
  }
  if (!resposta.ok) {
    throw new Error(`Resposta inesperada: ${resposta.status}`);
  }
  const corpo: unknown = await resposta.json();
  if (typeof corpo === "object" && corpo !== null && (corpo as { banco?: unknown }).banco === "ok") {
    return "ok";
  }
  throw new Error("Resposta inesperada do servidor");
}
