import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Em desenvolvimento, /health vai para o servidor Spring na porta 8080.
// Na imagem, a tela é servida pelo próprio servidor (ADR-001).
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      "/health": "http://localhost:8080",
      "/api": "http://localhost:8080",
    },
  },
});
