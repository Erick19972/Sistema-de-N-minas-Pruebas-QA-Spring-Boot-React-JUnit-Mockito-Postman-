import SetBSBreadcrumbs from "@utilitiesComponents/SetBSBreadcrumbs";
import CastForEducationIcon from "@mui/icons-material/CastForEducation";
import { useAuthContext } from "@asgardeo/auth-react";
// import { clearLocalAuth, isLocalAuth } from "@modulesComponents/Login/Login";

import { Link, Outlet, useLocation, useNavigate } from "react-router-dom";
import Navbar from "./Navbar";
import Footer from "./Footer";
// import Sidebar from "./Sidebar"
import { useEffect, useState } from "react";
import { Breadcrumb, Container } from "react-bootstrap";
import Sidebar from "./Sidebar";
import Offcanvas from "react-bootstrap/Offcanvas";
import * as FaIcons from "react-icons/fa";
import * as Fa6Icons from "react-icons/fa6";
import * as MdIcons from "react-icons/md";
import * as BiIcons from "react-icons/bi";
import * as BsIcons from "react-icons/bs";
import * as LuIcons from "react-icons/lu";
import * as LiaIcons from "react-icons/lia";
import * as RiIcons from "react-icons/ri";
import * as Io5Icons from "react-icons/io5";
import { loadHook as loadState, SharedState } from "@utils/lattice-design";
import { SIAPSEZ } from "@utils/SIAPSEZ";
import AccessService from "../services/access.service";
import computedStyles from "@utils/computedStyles";

const useCurrentBreadcrumbs = SharedState([]);

export default function Layout() {
  const [show, setShow] = useState(false);
  const [theme] = loadState("useTheme");

  const handleClose = () => setShow(false);
  const handleShow = () => setShow(true);

  return (
    <div>
      <div id="Layout">
        {theme && <style>{computedStyles(theme)}</style>}
        <Navbar handleShow={handleShow} />

        <Motor>
          <Outlet />
        </Motor>

        <Footer />
      </div>

      <SideMenu show={show} handleClose={handleClose} handleShow={handleShow} />
      {/* <OldLayout /> */}
    </div>
  );
}

function Motor({ children }) {
  const [currentBreadcrumbs, setCurrentBreadcrumbs] = useCurrentBreadcrumbs();
  const [currentTitle, setCurrentTitle] = useState("");
  const location = useLocation();
  const [theme] = loadState("useTheme");

  useEffect(() => {
    setCurrentTitle(SetBSBreadcrumbs(location).title);
    setCurrentBreadcrumbs(SetBSBreadcrumbs(location).breadcrumbs);
  }, [location]);

  return (
    <div id="MotorSIAPSEZ" className="custom-container mt-2">
      <style>{`
                #BradcrumbsEngine li a {
                    color: var(--${theme});
                }
            `}</style>
      <BreadcrumbsEngine />
      <h2
        className={`mb-4`}
        style={{
          color: "#52525b",
          fontSize: "1.8rem",
        }}
      >
        {currentTitle}
      </h2>
      {children}
    </div>
  );
}

function BreadcrumbsEngine() {
  const [currentBreadcrumbs] = useCurrentBreadcrumbs();

  return (
    <Breadcrumb style={{ marginBottom: "-0.5rem" }} id="BradcrumbsEngine">
      {currentBreadcrumbs.map((breadcrumb, index) => {
        const isLast = index === currentBreadcrumbs.length - 1;
        return (
          <Breadcrumb.Item
            key={breadcrumb.path}
            active={isLast}
            linkAs={!isLast ? Link : undefined}
            linkProps={!isLast ? { to: breadcrumb.path } : {}}
          >
            {breadcrumb.name}
          </Breadcrumb.Item>
        );
      })}
    </Breadcrumb>
  );
}

function SideMenu({ show, handleShow, handleClose }) {
  const [theme] = loadState("useTheme");
  const { state, signOut } = useAuthContext();
  const navigate = useNavigate(); // For redirecting after logout
  const [usuarioSIAPSEZ, setUsuarioSIAPSEZ] = loadState("useUsuario");
  const [permisos, setPermisos] = loadState("usePermisos");
  const [linkItems, setLinkItems] = useState([]);
  const iconLibraries = {
    Fa: [FaIcons, Fa6Icons],
    Md: [MdIcons],
    Bi: [BiIcons],
    Bs: [BsIcons],
    Lu: [LuIcons],
    Lia: [LiaIcons],
    Ri: [RiIcons],
    Io: [Io5Icons],
  };

  const getIconComponent = (iconName) => {
    if (!iconName || typeof iconName !== "string") {
      console.warn("Icono no definido o no es una cadena:", iconName);
      return "";
    }

    const prefixMatch = iconName.match(/^([A-Z][a-z]{1,2})/);
    const prefix = prefixMatch ? prefixMatch[0] : null;

    const libraries = iconLibraries[prefix];

    if (libraries) {
      for (const lib of libraries) {
        if (lib[iconName]) {
          return lib[iconName];
        }
      }
    }

    console.warn(
      `Icono "${iconName}" no encontrado en las librerías cargadas.`
    );
    return null;
  };
  const handleLogout = () => {
    SIAPSEZ.auth.logout(); // Local logout
    setUsuarioSIAPSEZ(null);
    setPermisos([]);
    if (state.isAuthenticated == true) {
      signOut();
      navigate("/"); // Redirect to login
    } else {
      navigate("/"); // Redirect to login
    }

    return;
  };

  useEffect(() => {
    const fetchMenuItems = async () => {
      if (usuarioSIAPSEZ.rolSistema.id) {
        let menuItemsFromRol = await AccessService.getAccessesFromRol(
          usuarioSIAPSEZ.rolSistema.id
        );
        setLinkItems(menuItemsFromRol);
      }
    };
    fetchMenuItems();
  }, [usuarioSIAPSEZ]);

  return (
    <Offcanvas
      className={"p-3"}
      show={show}
      onHide={handleClose}
      placement="end"
    >
      <Offcanvas.Header closeButton>
        <Offcanvas.Title>
          <LogoMenu />
        </Offcanvas.Title>
      </Offcanvas.Header>

      <Offcanvas.Body className="d-flex flex-column h-100">
        <div className="d-flex flex-column flex-grow-1">
          {linkItems &&
            linkItems.map(({ id, icono, link, title }) => {
              const IconComponent = getIconComponent(icono);
              return (
                <Link
                  onClick={() => {
                    handleClose();
                  }}
                  key={id}
                  className={`sideBarMenuLink my-2 text-${theme}`}
                  to={`/${link}`}
                >
                  {IconComponent && <IconComponent />}
                  <span className={`text-gray`}>{title}</span>
                </Link>
              );
            })}
        </div>

        <button onClick={handleLogout} className={`mt-auto bg-${theme}`}>
          Cerrar Sesión
        </button>
      </Offcanvas.Body>
    </Offcanvas>
  );
}

function LogoMenu() {
  const [theme] = loadState("useTheme");
  return (
    <div className=" d-flex align-items-center mainLogo">
      <CastForEducationIcon
        style={{ fontSize: "1.6rem" }}
        className={`me-2 text-${theme}`}
      />

      <h1
        className={`text-${theme}`}
        style={{
          fontSize: "1.5rem",
          letterSpacing: "4px",
          margin: 0,
          fontWeight: "600",
        }}
      >
        SIAPSEZ
      </h1>
    </div>
  );
}

function OldLayout() {
  const [collapsed, setCollapsed] = useState(false);

  const toggleCollapse = () => {
    setCollapsed(!collapsed);
  };

  return (
    <div className="">
      <Navbar />
      <div className="d-flex">
        <Sidebar collapsed={collapsed} onCollapseToggle={toggleCollapse} />
        <div className={`main-content ${collapsed ? "collapsed" : ""}`}>
          <div className="page-content">
            <Outlet />
          </div>
        </div>
      </div>
    </div>
  );
}
