import { loadHook as loadState } from "@utils/lattice-design";
import { useEffect } from "react";
import {
    Container,
    Row,
    Col,
    Card,
    Button,
} from "react-bootstrap";
import {
    FiMail,
    FiCalendar,
    FiLock,
    FiFile,
    FiUser,
    FiHome,
} from "react-icons/fi";

const GUINDA = "#4b0f0f";
const GUINDA_LIGHT = "#5b1717";

export default function MiPerfil({
    datos = {
        nombre: "Juan Alfonso Perez Chan",
        puesto: "Secretario General Administrativo",
        area: "Coordinación General",
        rfc: "JUPE309123B4",
        curp: "JUPE809912HMNRZV06",
        correo: "juan.perez@ejemplo.gob.mx",
        telefono: "55 1234 5678",
        fechaIngreso: "1 de Marzo de 2015",
        dependencia: "Secretaría de Administración",
        ultimoAcceso: "1 de Marzo de 2025, 14:32 hrs",
    },
}) {
    const [usuario] = loadState("useUsuario");

    useEffect(() => {
        console.log(usuario);
    }, [usuario]);

    return (
        <div className="w-100">
            {usuario && (
                <Container
                    fluid
                    className="py-5"
                >
                    <Row className="g-5 align-items-start">
                        {/* IZQUIERDA */}
                        <Col
                            xl={5}
                            lg={6}
                            className="text-center"
                        >
                            <div
                                className="rounded-circle d-flex align-items-center justify-content-center shadow-sm mx-auto mb-4"
                                style={{
                                    width: 200,
                                    height: 200,
                                    background:
                                        "radial-gradient(70% 70% at 50% 30%, #ffd8c2 0%, #ffe8dc 60%, #fff6f1 100%)",
                                    border: "8px solid #fff",
                                }}
                            >
                                <FiUser
                                    size={84}
                                    color={GUINDA_LIGHT}
                                />
                            </div>

                            <div className="mb-3">
                                <h3
                                    className="fw-bold mb-1"
                                    style={{ fontSize: 26 }}
                                >
                                    {usuario.nombre}
                                </h3>
                                <div className="text-muted">
                                    {usuario.rolSistema.nombre}
                                </div>
                                <div
                                    className="fw-semibold mt-1"
                                    style={{
                                        color: GUINDA,
                                    }}
                                >
                                    {datos.area}
                                </div>
                            </div>

                            <Button
                                size="lg"
                                style={{
                                    backgroundColor: GUINDA,
                                    border: "none",
                                }}
                                className="px-4 rounded-3 shadow-sm"
                            >
                                Editar perfil
                            </Button>

                            <div
                                className="text-muted mt-4"
                                style={{ fontSize: 13 }}
                            >
                                Último acceso:{" "}
                                {datos.ultimoAcceso}
                            </div>
                        </Col>

                        {/* DERECHA */}
                        <Col
                            xl={7}
                            lg={6}
                        >
                            <Card
                                className="border-0 shadow-sm"
                                style={{ borderRadius: 14 }}
                            >
                                <Card.Body className="p-4 p-xl-5">
                                    <InfoRow
                                        icon={
                                            <FiFile
                                                size={22}
                                            />
                                        }
                                        label="RFC"
                                        value={usuario.rfc}
                                    />
                                    {/* <InfoRow
                                        icon={
                                            <FiUser
                                                size={22}
                                            />
                                        }
                                        label="CURP"
                                        value={datos.curp}
                                    />
                                    <InfoRow
                                        icon={
                                            <FiMail
                                                size={22}
                                            />
                                        }
                                        label={datos.correo}
                                        value={
                                            datos.telefono
                                        }
                                        isBoldLabel
                                    />
                                    <InfoRow
                                        icon={
                                            <FiCalendar
                                                size={22}
                                            />
                                        }
                                        label="Fecha de ingreso"
                                        value={
                                            datos.fechaIngreso
                                        }
                                    /> 
                                    <InfoRow
                                        icon={
                                            <FiHome
                                                size={22}
                                            />
                                        }
                                        label="Dependencia/Unidad administrativa"
                                        value={
                                            datos.dependencia
                                        }
                                    /> */}
                                </Card.Body>
                            </Card>
                        </Col>
                    </Row>

                    {/* Botón centrado en toda la pantalla 
                    <div className="text-center mt-5">
                        <Button
                            size="lg"
                            className="px-5 py-2 rounded-3 shadow-sm d-inline-flex align-items-center gap-2"
                            style={{
                                backgroundColor: GUINDA,
                                border: "none",
                            }}
                        >
                            <FiLock />
                            Cambiar contraseña
                        </Button>
                    </div>*/}
                </Container>
            )}
        </div>
    );
}

function InfoRow({
    icon,
    label,
    value,
    isBoldLabel = false,
}) {
    return (
        <div className="d-flex align-items-start gap-3 mb-4">
            <div
                className="rounded-3 d-flex align-items-center justify-content-center"
                style={{
                    width: 48,
                    height: 48,
                    backgroundColor: "#f5eaea",
                    color: GUINDA,
                    flex: "0 0 48px",
                }}
            >
                {icon}
            </div>
            <div className="flex-grow-1">
                <div
                    className={
                        isBoldLabel
                            ? "fw-bold"
                            : "text-muted fw-bold"
                    }
                    style={{ fontSize: 14 }}
                >
                    {label}
                </div>
                <div style={{ fontSize: 16 }}>{value}</div>
            </div>
        </div>
    );
}

// import { FaUserGraduate } from "react-icons/fa6";
// import { useAuthContext } from "@asgardeo/auth-react";
// import { useEffect, useState } from "react";
// import { loadHook as loadState } from "@utils/lattice-design";

// export default function Perfil() {
//   const { getDecodedIDToken, getAccessToken, getBasicUserInfo } =
//     useAuthContext();
//   const [accesToken, setAccesToken] = useState(false);
//   const [userDetails, setUserDetails] = useState(false);

//   useEffect(() => {
//     getDecodedIDToken()
//       .then((decodedIDToken) => {
//         console.log(decodedIDToken);
//       })
//       .catch((error) => {
//         console.log(error);
//       });

//     getAccessToken()
//       .then((accessToken) => {
//         setAccesToken(accessToken);
//       })
//       .catch((error) => {
//         console.log(error);
//       });

//     getBasicUserInfo()
//       .then((basicUserDetails) => {
//         const array = Object.entries(basicUserDetails);
//         setUserDetails(array);
//       })
//       .catch((error) => {
//         console.log(error);
//       });
//   }, []);

//   return (
//     <div>
//       <UserName userDetails={userDetails} />

//       <DatosDeUsuario/>

//       {/* <BasicUserInfo userDetails={userDetails} />
//       <AccessToken accesToken={accesToken} /> */}
//     </div>
//   );
// }

// function DatosDeUsuario(){
//   const [usuario, setUsuario] = loadState("useUsuario")

//   return (
//     <div className="d-flex flex-column">
//       <img className="mb-4" style={{width: "15vw", border: "1px solid black"}} src={`/img/perfil/${usuario.foto}`}/>
//       <p><b>Nombre: </b>{usuario.nombre}</p>
//       <p><b>R.F.C.: </b>{usuario.rfc}</p>
//       <p><b>Rol: </b>{usuario.rolSistema.nombre}</p>
//       <p><b>Permisos: </b>{JSON.stringify(usuario.rolSistema.menuItems)}</p>
//     </div>
//   )
// }

// function UserName({ userDetails }) {
//   const [usuario, setUsuario] = loadState("useUsuario")
//   const [theme] = loadState("useTheme")

//   useEffect(() => {
//     console.log(userDetails);
//   }, []);

//   return (
//     <div className="d-flex align-items-center mb-4">
//       <FaUserGraduate
//         className={`me-3 text-${theme}`}
//         style={{ fontSize: "1.98rem" }}
//       />
//       {/* <h1 className="m-0">Nombre Apellido</h1> */}
//       {/* <h1 className="m-0">{userDetails ? userDetails[2][1] : ""}</h1> */}
//       <h1 className="m-0">{usuario.nombre}</h1>
//     </div>
//   );
// }

// function BasicUserInfo({ userDetails }) {
//   return (
//     <div className="mb-5">
//       <h3 className="mb-3 text-decoration-underline">getBasicUserInfo</h3>
//       {userDetails &&
//         userDetails.map((detail) => {
//           return (
//             <p key={detail[0]}>
//               <b>{detail[0]}: </b>
//               <span>{detail[1]}</span>
//             </p>
//           );
//         })}
//     </div>
//   );
// }

// function AccessToken({ accesToken }) {
//   return (
//     <div>
//       <h4 className="mb-3 text-decoration-underline">getAccessToken</h4>
//       <p>
//         <b>Access Token: </b>
//       </p>
//       <textarea
//         style={{ width: "60rem", height: "20rem" }}
//         defaultValue={accesToken}
//       />
//     </div>
//   );
// }
