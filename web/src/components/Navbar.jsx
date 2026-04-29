import CastForEducationIcon from "@mui/icons-material/CastForEducation";
import { useAuthContext } from "@asgardeo/auth-react";
import { useEffect, useState } from "react";
import { Nav } from "react-bootstrap";
import { FaUserGraduate } from "react-icons/fa6";
import { RiMenu5Fill } from "react-icons/ri";
import { Link } from "react-router-dom";
import { FiMenu } from "react-icons/fi";
import { CgMenuGridO } from "react-icons/cg";
import { CgMenuGridR } from "react-icons/cg";
import { IoNotifications } from "react-icons/io5";
import { loadHook as loadState } from "@utils/lattice-design";
import { SIAPSEZ } from "@utils/SIAPSEZ";

export default function Navbar({ handleShow }) {
    const [theme] = loadState("useTheme")
    const { getBasicUserInfo, getIDToken, getDecodedIDToken } =
        useAuthContext();

    // useEffect(() => {
    //   getDecodedIDToken()
    //     .then((decodedIDToken) => {
    //       console.log(decodedIDToken.username);
    //     })
    //     .catch((error) => {
    //       console.log(error);
    //     });
    // }, []);

    return (
        <>
            {/* <p className="text-center">{JSON.stringify(user)}</p> */}
            {/* <button onClick={()=>{setUser({rfc: "test"})}}>test</button> */}
            <div id="NavBar" className={`bg-${theme}`}>
                <div className="custom-container d-flex align-items-center justify-content-between">
                    <LogoNavbar />
                    <NavMenu handleShow={handleShow} />
                </div>
            </div>
        </>
    );
}

function LogoNavbar() {
    return (
        <Link to={"/"}>
            <div className="logo d-flex align-items-center mainLogo">
                <CastForEducationIcon
                    style={{ fontSize: "1.5rem", color: "white" }}
                    className="me-2"
                />

                <h1
                    style={{
                        fontSize: "1.3rem",
                        letterSpacing: "4px",
                        color: "white",
                        margin: 0,
                        fontWeight: "500",
                    }}
                >
                    SIAPSEZ
                </h1>
            </div>
        </Link>
    );
}

function NavMenu({ handleShow }) {
    return (
        <Nav
            className="d-flex align-items-center gap-4"
            style={{ height: "100%" }}
        >
            <NavPerfil />

            <IoNotifications className="navMenuIcon" />
            <FiMenu onClick={handleShow} className="navMenuIcon" />
            {/* <RiMenu5Fill onClick={handleShow} className="navMenuIcon" /> */}
            {/* <CgMenuGridO onClick={handleShow} className="navMenuIcon" /> */}
        </Nav>
    );
}

function NavPerfil() {
    // const [RFC, setRFC] = useState("");
    // const { getBasicUserInfo } = useAuthContext();
    const [usuarioSIAPSEZ] = loadState("useUsuario");

    // useEffect(() => {
    //     getBasicUserInfo()
    //         .then((basicUserInfo) => {
    //             console.log(basicUserInfo);
    //             setRFC(basicUserInfo.username);
    //         })
    //         .catch((error) => {
    //             console.log(error);
    //         });
    //     // console.log(user);
    // }, []);

    return (
        <Link to="/perfil">
            <div className="navMenuIcon navPerfilItem d-flex align-items-center gap-2">
                <p
                    id="NavbarNombre"
                    className="m-0 p-0 text-white"
                    style={{ fontSize: "1rem", fontWeight: "lighter" }}
                >
                    {/* {usuarioSIAPSEZ && (usuarioSIAPSEZ.nombre || RFC)} */}
                    {usuarioSIAPSEZ?.nombre || ""}
                </p>
                <FaUserGraduate style={{ fontSize: "1.2rem" }} />
            </div>
        </Link>
    );
}
