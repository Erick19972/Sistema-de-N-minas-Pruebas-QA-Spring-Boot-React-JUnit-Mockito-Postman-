import { Carousel } from "react-bootstrap";
import { useLocation } from "react-router-dom";
import "../PortalEmpleado/PortalEmpleado.css";
import MenuItems from "../../common/MenuItems";
import { useEffect, useState } from "react";
import ImagenesService from "@services/imagenesSistema.service";
import LoaderFullWidth from "@common/LoaderFullWidth";

export default function PortalEmpleado() {
    const { pathname } = useLocation();
    const [carousels, setCarousels] = useState({
        principal: { images: [], config: {} },
        lateral: { images: [], config: {} },
    });
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchCarouselData = async () => {
            try {
                setLoading(true);
                const [tiposUso, todasLasImagenes] =
                    await Promise.all([
                        ImagenesService.getTiposUsoImagenes(),
                        ImagenesService.getImagenesData(),
                    ]);

                const imagenesConSrc = await Promise.all(
                    todasLasImagenes.map(async (img) => {
                        try {
                            const file =
                                await ImagenesService.getImagenBlobById(
                                    img.id
                                );
                            const src =
                                URL.createObjectURL(file);
                            return { ...img, src };
                        } catch (e) {
                            console.error(
                                `Error al cargar el blob de la imagen ${img.id}`,
                                e
                            );
                            return { ...img, src: null };
                        }
                    })
                );

                const tipoPrincipal = tiposUso.find(
                    (t) =>
                        t.usoDescripcion?.toLowerCase() ===
                        "principal"
                );
                const tipoLateral = tiposUso.find(
                    (t) =>
                        t.usoDescripcion?.toLowerCase() ===
                        "lateral"
                );

                setCarousels({
                    principal: {
                        images: tipoPrincipal
                            ? imagenesConSrc.filter(
                                  (img) =>
                                      img.tipoUsoId ===
                                      tipoPrincipal.id
                              )
                            : [],
                        config: tipoPrincipal || {},
                    },
                    lateral: {
                        images: tipoLateral
                            ? imagenesConSrc.filter(
                                  (img) =>
                                      img.tipoUsoId ===
                                      tipoLateral.id
                              )
                            : [],
                        config: tipoLateral || {},
                    },
                });
            } catch (error) {
                console.error(
                    "Error al cargar los datos del portal:",
                    error
                );
            } finally {
                setLoading(false);
            }
        };

        fetchCarouselData();
    }, []);
    return (
        <div
            id="PortalEmpleado"
            className="w-100 d-flex flex-column flex-lg-row gap-4"
        >
            <div className="d-flex flex-column justify-content-between gap-2 content flex-grow-1">
                <MenuItems
                    path={pathname}
                    id="menuPortalEmpleado"
                    className="defaultMenuGrid mb-5"
                />

                {loading && <LoaderFullWidth />}
                {!loading &&
                    carousels.principal.images.length >
                        0 && (
                        <BannerDinamico
                            carrete={
                                carousels.principal.images
                            }
                            w={"100%"}
                            h={
                                carousels.principal.config
                                    .alto
                                    ? `${carousels.principal.config.alto}px`
                                    : "15rem"
                            }
                            style={{
                                border: "3px solid black",
                                boxShadow:
                                    "-4px 4px 10px rgba(0,0,0,0.4)",
                                borderRadius: "1.5rem",
                            }}
                        />
                    )}
            </div>

            {loading && (
                <div style={{ width: "35%" }}>
                    <LoaderFullWidth />
                </div>
            )}
            {!loading &&
                carousels.lateral.images.length > 0 && (
                    <BannerDinamico
                        carrete={carousels.lateral.images}
                        w={
                            carousels.lateral.config.ancho
                                ? `${carousels.lateral.config.ancho}px`
                                : "35%"
                        }
                        h={
                            carousels.lateral.config.alto
                                ? `${carousels.lateral.config.alto}px`
                                : "18rem"
                        }
                        style={{
                            boxShadow:
                                "3px 3px 10px rgba(0,0,0,0.5)",
                            alignSelf: "flex-start",
                            borderRadius: "1rem",
                            maxWidth: "100%",
                        }}
                    />
                )}
        </div>
    );
}

export function BannerDinamico({
    carrete,
    w = "100%",
    h = "100%",
    style = {},
}) {
    return (
        <Carousel
            controls={true}
            indicators={false}
            interval={5000}
            ride={"ride"}
            style={{
                height: h,
                width: w,
                ...style,
            }}
            className="banner-hover carrusel"
        >
            {carrete.map((rollo, i) => (
                <Carousel.Item key={i}>
                    <img
                        className="w-100"
                        style={{
                            borderRadius:
                                style.borderRadius ||
                                "1rem",
                            objectFit: "cover",
                            width: "100%",
                            height: h,
                            backgroundColor: "#f0f0f0",
                        }}
                        src={rollo.src}
                        alt={rollo.titulo || `Slide ${i}`}
                    />
                </Carousel.Item>
            ))}
        </Carousel>
    );
}
