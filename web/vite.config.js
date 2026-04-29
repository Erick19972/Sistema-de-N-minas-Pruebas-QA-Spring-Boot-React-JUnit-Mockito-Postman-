import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import basicSsl from "@vitejs/plugin-basic-ssl";
import path from "path";

// https://vitejs.dev/config/
export default defineConfig(
  {
    plugins: [react(), basicSsl()],
    server: {
      port: 3000, // Cambia el puerto al que prefieras
    },
    resolve: {
      alias: {
        "@": path.resolve(__dirname, "src"), // Alias para src
        "@modulesComponents": path.resolve(__dirname, "src/components/Modules"),
        "@utilitiesComponents": path.resolve(
          __dirname,
          "src/components/utilities"
        ),
        "@assets": path.resolve(__dirname, "src/assets"),
        "@utils": path.resolve(__dirname, "src/utils"),
        "@services": path.resolve(__dirname, "src/services"),
        "@common": path.resolve(__dirname, "src/components/common"),
        "@hooks": path.resolve(__dirname, "src/hooks"),
      },
    },

    build: {
      minify: "terser",
      terserOptions: {
        compress: {
          drop_console: true,
          drop_debugger: true,
        },
      },
    },
  }
  /*logLevel: 'info',
  
  build: {
    sourcemap: true,
    rollupOptions: {
      onwarn(warning, warn) {
        console.warn("⚠️ Rollup warning:", warning.message);
      },
      output: {
        manualChunks(id) {
          if (id.includes('node_modules')) {
            if (id.includes('react')) return 'react';
            if (id.includes('mui')) return 'mui';
            if (id.includes('d3')) return 'd3';
            if (id.includes('recharts')) return 'recharts';
            return 'vendor';
          }
        }
      }
    }
  }*/
);
