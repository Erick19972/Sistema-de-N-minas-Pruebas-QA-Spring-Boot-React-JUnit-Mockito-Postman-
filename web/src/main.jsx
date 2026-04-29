import { createRoot } from "react-dom/client";
import "bootstrap/dist/css/bootstrap.min.css";
import "react-form-wizard-component/dist/style.css";
import "./assets/css/variables.css";
// import "./assets/css/index.css";
import { BrowserRouter } from "react-router-dom";
import Rutas from "./Rutas.jsx";
import { AuthProvider } from "@asgardeo/auth-react";
import "./main.css";
import "./theme.css";
import "./motorSIAPSEZ.css";
import "./responsive.css";
import "./pagination.css";
import { AppContext, SharedState, loadHook } from "@utils/lattice-design";
import Loader from "@utilitiesComponents/Loader/Loader";
import { useEffect, Suspense } from "react";
import AuthInterceptor from "./AuthInterceptor";

const config = {
  signInRedirectURL: import.meta.env.VITE_AUTH_SIGN_IN_REDIRECT_URL,
  signOutRedirectURL: import.meta.env.VITE_AUTH_SIGN_OUT_REDIRECT_URL,
  clientID: import.meta.env.VITE_AUTH_CLIENT_ID,
  baseUrl: import.meta.env.VITE_WSO2_URL,
  // scopes: ["openid", "profile", "message.read", "groups"],
  //scope: ["profile", "message.read", "groups"],
  scope: [
    "openid",
    "address",
    "email",
    "groups",
    "profile",
    "roles",
    "offline_access",
  ],
};

AppContext({
  useUsuario: SharedState(null),
  useLocalAuth: SharedState(false),
  useDOM: SharedState({
    title: "Inicio",
  }),
  useSlider: SharedState([]),
  useTest: SharedState(null),
  useLoader: SharedState(false),
  useTrabajador: SharedState({}),
  useOpcionesFiltro: SharedState([
    { value: "nombre", title: "Nombre" },
    { value: "cedula", title: "Cédula" },
    { value: "rfc", title: "RFC" },
    { value: "nss", title: "NSS" },
    { value: "curp", title: "CURP" },
  ]),
  useTheme: SharedState("wine"),
  useNextTabWizard: SharedState(true),
  usePermisos: SharedState([]),
  useTramiteReady: SharedState(false),
});

function App() {
  return (
    <BrowserRouter future={{ v7_relativeSplatPath: true }}>
      <AuthProvider config={config}>
        <MainLayoutConfig />
        <Suspense fallback={<Loader />}>
          <AuthInterceptor>
            <Rutas />
          </AuthInterceptor>
        </Suspense>
      </AuthProvider>
    </BrowserRouter>
  );
}

function MainLayoutConfig() {
  const [DOM] = loadHook("useDOM");
  const [theme, setTheme] = loadHook("useTheme");

  useEffect(() => {
    const LocalTheme = localStorage.getItem("theme");
    if (LocalTheme) {
      setTheme(LocalTheme);
    }
  }, []);
  return (
    <>
      <title>SIAPSEZ</title>
      <Loader />
    </>
  );
}

createRoot(document.getElementById("root")).render(<App />);
