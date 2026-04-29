import { BsTwitterX, BsInstagram } from "react-icons/bs";
import { FaFacebookSquare } from "react-icons/fa";
import { loadHook as loadState } from "@utils/lattice-design";
import ImagenesService from "@services/imagenesSistema.service";
import { useEffect, useState } from "react";

export default function Footer() {
    const [theme] = loadState("useTheme");
    const [logoData, setLogoData] = useState({
        src: null,
        config: {},
    });

    useEffect(() => {
        const fetchFooterLogo = async () => {
            try {
                const [tiposUso, todasLasImagenes] =
                    await Promise.all([
                        ImagenesService.getTiposUsoImagenes(),
                        ImagenesService.getImagenesData(),
                    ]);
                const tipoFooter = tiposUso.find(
                    (t) =>
                        t.nombreSeccion?.toLowerCase() ===
                        "footer"
                );

                if (tipoFooter) {
                    const imagenFooter =
                        todasLasImagenes.find(
                            (img) =>
                                img.tipoUsoId ===
                                tipoFooter.id
                        );

                    if (imagenFooter) {
                        const file =
                            await ImagenesService.getImagenBlobById(
                                imagenFooter.id
                            );
                        const src =
                            URL.createObjectURL(file);
                        setLogoData({
                            src: src,
                            config: tipoFooter,
                        });
                    }
                }
            } catch (error) {
                console.error(
                    "Error al cargar el logo del footer:",
                    error
                );
            }
        };

        fetchFooterLogo();
    }, []);

    return (
        <div
            id="Footer"
            className={`bg-${theme}`}
        >
            <div className="custom-container align-items-center">
                <Goto logoData={logoData} />
                <Directorio />
            </div>
        </div>
    );
}

function Goto({ logoData }) {
    return (
        <div
            id="GoTo"
            className="d-flex align-items-center"
        >
            <div id="LogoDesktop">
                <img
                    src={
                        logoData.src ||
                        "/logo-2021-2027.png"
                    }
                    alt="Logo del Gobierno"
                    style={{
                        width: "12.3rem",
                        height: "auto",
                        // width: logoData.config.ancho ? `${logoData.config.ancho}px` : "13rem",
                        // height: logoData.config.alto ? `${logoData.config.alto}px` : "auto",
                        objectFit: "contain",
                        paddingRight: "1rem",
                    }}
                />
            </div>

            <img
                id="LogoMobile"
                src="/favicon.png"
                alt="Favicon"
                style={{
                    width: "3rem",
                    objectFit: "cover",
                }}
            />
            <a
                href="https://maps.app.goo.gl/XT5FcKra8VnktYyV6"
                target="_blank"
                rel="noopener noreferrer"
                id="LinkToMap"
                style={{
                    width: "15rem",
                    fontSize: "0.9rem",
                    marginLeft: "1.2rem",
                    color: "white",
                    fontWeight: "lighter",
                    // marginBottom: "0.4rem",
                }}
            >
                Lateral López Portillo No. 305, Fracc.
                Dependencias Federales, Guadalupe, Zac.,
                C.P. 98618
            </a>
        </div>
    );
}

function Directorio() {
    return (
        <div
            id="Directorio"
            className="d-flex flex-column gap-1 align-items-end"
        >
            <b
                className="text-white"
                style={{
                    fontSize: "1rem",
                    fontWeight: "500",
                }}
            >
                Directorio
            </b>
            <p
                className="directorioLink"
                style={{ fontSize: "0.9rem" }}
            >
                +52 492 923 9600
            </p>
            <p
                className="directorioLink"
                style={{ fontSize: "0.9rem" }}
            >
                contacto@seduzac.com
            </p>
            <SocialMenu />
        </div>
    );
}

function SocialMenu() {
    return (
        <div
            id="SocialMenu"
            className="d-flex mt-1"
            style={{ gap: "0.6rem" }}
        >
            <FaFacebookSquare className="directorioIcon" />
            <BsInstagram className="directorioIcon" />
            <BsTwitterX className="directorioIcon" />
        </div>
    );
}
