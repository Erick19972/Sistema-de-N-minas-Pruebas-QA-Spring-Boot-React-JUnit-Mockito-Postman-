import { useEffect, useState } from "react";
import { useAuthContext } from "@asgardeo/auth-react";
import {
  Carousel,
  Image,
  Button,
  Container,
  Form,
  Spinner,
} from "react-bootstrap";
import CastForEducationIcon from "@mui/icons-material/CastForEducation";
import { useNavigate, useLocation } from "react-router-dom";
import { useResponsiveProp } from "../../../hooks/useResponsiveProp";
import { loadHook as loadState } from "@utils/lattice-design";
import { SIAPSEZ } from "@utils/SIAPSEZ";
import UserService from "../../../services/user.service";
import ImagenesService from "../../../services/imagenesSistema.service";

export default function Login() {
  return <LoginUI />;
}

function LoginUI() {
  return (
    <div
      className="login-container d-flex"
      style={{ height: "100vh", width: "100vw" }}
    >
      <style>{loginResponsiveCSS}</style>
      <ImageSlider />
      <LoginForm />
    </div>
  );
}

function ImageSlider() {
  const slides = [
    "bg-login.jpg",
    "slider/slide-1.jpg",
    "slider/slide-2.jpg",
    "slider/slide-3.jpg",
    "slider/slide-4.jpg",
    "slider/slide-5.jpg",
  ];

  return (
    <Carousel
      controls={false}
      indicators={false}
      interval={3000}
      className="w-60 h-100 imageSlider"
      fade
    >
      {slides.map((slide) => (
        <Carousel.Item key={slide} style={{ height: "100%" }}>
          <img
            className="d-block w-100 h-100"
            src={slide}
            style={{ objectFit: "cover", height: "100%" }}
          />
        </Carousel.Item>
      ))}
    </Carousel>
  );
}

function LoginForm() {
  const [theme] = loadState("useTheme");
  const [logoData, setLogoData] = useState({ src: null, config: {} });
  const [isLogoLoading, setIsLogoLoading] = useState(true);
  useEffect(() => {
    let objectUrl = null;
    const fetchLoginLogo = async () => {
      setIsLogoLoading(true);
      try {
        const [tiposUso, todasLasImagenes] = await Promise.all([
          ImagenesService.getTiposUsoImagenes(),
          ImagenesService.getImagenesData(),
        ]);
        const tipoLogo = tiposUso.find(
          (t) => t.nombreSeccion?.toLowerCase() === "footer"
        );
        if (tipoLogo) {
          const imagenLogo = todasLasImagenes.find(
            (img) => img.tipoUsoId === tipoLogo.id
          );
          if (imagenLogo) {
            const file = await ImagenesService.getImagenBlobById(imagenLogo.id);
            objectUrl = URL.createObjectURL(file);
            setLogoData({ src: objectUrl, config: tipoLogo });
          }
        }
      } catch (error) {
        console.error("Error al cargar el logo del login:", error);
      } finally {
        setIsLogoLoading(false);
      }
    };

    fetchLoginLogo();
    return () => {
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, []);

  return (
    <div
      className={`d-flex bg-${theme} justify-content-center align-items-center w-40 h-100 text-white`}
    >
      <Container
        className="d-flex flex-column align-items-center gap-4 justify-content-between"
        style={{
          backgroundColor: "transparent",
          width: "60%",
          height: "50vh",
        }}
      >
        <LogoLogin />
        <LoginButtons />
        <div style={{ height: "50px" }}>
          {isLogoLoading ? (
            <Spinner animation="border" variant="light" />
          ) : (
            <Image
              src={logoData.src || "logo-2021-2027.png"}
              style={{
                width: logoData.config.ancho
                  ? `${logoData.config.ancho}px`
                  : "10rem",
                height: logoData.config.alto
                  ? `${logoData.config.alto}px`
                  : "auto",
                objectFit: "contain",
              }}
            />
          )}
        </div>
      </Container>
    </div>
  );
}

function LoginButtons() {
  const btnFontSize = useResponsiveProp(["0.8rem", "1rem"]);
  const btnWidth = useResponsiveProp(["180px", "220px", "220px"]);
  const [theme] = loadState("useTheme");
  const [, setUsuarioSIAPSEZ] = loadState("useUsuario");
  const navigate = useNavigate();

  const { state, signIn, getBasicUserInfo } = useAuthContext();

  const [showRFCForm, setShowRFCForm] = useState(false);

  useEffect(() => {
    if (state.isAuthenticated) {
      getBasicUserInfo().then((userInfo) => {
        const formattedUserInfo = {
          nombre: userInfo.displayName,
          correo: userInfo.email,
          rfc: userInfo.username.toUpperCase(),
          foto: "owl1.jpg",
        };

        SIAPSEZ.auth.login(formattedUserInfo);
        setUsuarioSIAPSEZ(formattedUserInfo);
        navigate("/");
      });
    }
  }, [state.isAuthenticated, getBasicUserInfo, setUsuarioSIAPSEZ, navigate]);

  if (showRFCForm) {
    return <RFCLoginForm setShowRFCForm={setShowRFCForm} loginMethod="local" />;
  }
  const buttonStyle = {
    width: btnWidth,
    padding: "12px",
    fontWeight: "bold",
    fontSize: btnFontSize,
    borderRadius: "0.5rem",
    borderColor: "transparent",
    color: "#6e1b10",
    transition: "0.3s",
  };

  return (
    <div className="d-flex flex-column gap-2">
      <Button
        style={buttonStyle}
        className={`shadow-lg bg-red-400`}
        onClick={() => signIn()}
      >
        Iniciar con ID Zacatecas
      </Button>
      {/* <Button
        style={{
          ...buttonStyle,
          marginTop: "10px",
        }}
        className="shadow-lg bg-red-400"
        onClick={() => setShowRFCForm(true)}
      >
        Usuario y contraseña
      </Button> */}
    </div>
  );
}

function RFCLoginForm({ loginMethod, setShowRFCForm }) {
  const [rfc, setRfc] = useState("");
  const [password, setPassword] = useState("");
  const [usuarioSIAPSEZ, setUsuarioSIAPSEZ] = loadState("useUsuario");
  const navigate = useNavigate();

  const { getAccessToken } = useAuthContext();

  const handleLocalLogin = () => {
    if (rfc == "" || password == "") {
      alert("RFC / Password Requerido");
      return;
    }

    UserService.authLogin()({ rfc: rfc, contrasena: password }).then(
      (response) => {
        console.log("local login");
        console.log(response.data);
        SIAPSEZ.auth.login({ ...response.data, foto: "owl1.jpg" });
        setUsuarioSIAPSEZ({ ...response.data, foto: "owl1.jpg" });
      }
    );
  };

  return (
    <div style={{ width: "100%", marginTop: "1rem" }}>
      <Form.Group className="mb-3">
        <Form.Control
          type="text"
          placeholder="Ingresa tu RFC"
          value={rfc}
          onChange={(e) => setRfc(e.target.value)}
          required
          className="text-center"
        />
      </Form.Group>

      <Form.Group className="mb-3">
        <Form.Control
          type="password"
          placeholder="Ingresa tu contraseña"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
          className="text-center"
        />
      </Form.Group>

      <Button
        className="m-auto w-100 mb-3 bg-red-400"
        variant="light"
        onClick={handleLocalLogin}
      >
        Iniciar sesión
      </Button>
      <style>
        {".back-link:hover { cursor: pointer; text-decoration: underline;}"}
      </style>
      <p
        className="back-link text-white text-center link"
        onClick={() => {
          setShowRFCForm(false);
        }}
      >
        Atras
      </p>
    </div>
  );
}

function LogoLogin() {
  const fontSize = useResponsiveProp(["2.2rem", "2.75rem", "3rem"]);
  const letterSpacing = useResponsiveProp(["9px", "12px", "12px"]);

  return (
    <div className="d-flex align-items-center mainLogo">
      <CastForEducationIcon
        style={{ fontSize, color: "white" }}
        className="me-3 logoSiapsez"
      />

      <h1
        style={{
          fontSize,
          letterSpacing: "12px",
          color: "white",
          margin: 0,
        }}
        className="textSiapsez"
      >
        SIAPSEZ
      </h1>
    </div>
  );
}

const loginResponsiveCSS = `
  .login-container {
    display: flex;
  }
  @media (max-width: 1080px) { /* Tablet breakpoint */
    .login-container .imageSlider { /* Targets ImageSlider */
      display: none;
    }
    .login-container .w-40 { /* Adjusts LoginForm width */
      width: 100% !important;
    }
  }

  @media (max-width: 840px) { /* Mobile breakpoint */
    .logoSiapsez .textSiapsez { 
      font-size: 2rem;
    }
  }
`;
