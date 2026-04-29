import { BannerDinamico } from "@modulesComponents/PortalEmpleado";
import Card from "@utilitiesComponents/card/Card";
import { useEffect, useState } from "react";
import { Button } from "react-bootstrap";
import ImagenesService from "@services/imagenesSistema.service";
import ImageForm from "@common/ImageForm";
import Imagecard from "@common/ImageCard";

export default function CarteleraInstitucional() {
  const [rollo, setRollo] = useState(null);
  const [documentos, setDocumentos] = useState([]);
  const [tiposUso, setTiposUso] = useState([]);
  const [show, setShow] = useState(false);
  const [tituloModal, setTituloModal] = useState("Agregar Imagen");

  const handleClose = () => {
    setShow(false);
    setTituloModal("Agregar Imagen");
    setRollo(null);
  };

  const handleShow = (titulo) => {
    setTituloModal(titulo);
    setShow(true);
  };

  const fetchData = async () => {
    try {
      const [dataImg, tiposUsoData] = await Promise.all([
        ImagenesService.getImagenesData(),
        ImagenesService.getTiposUsoImagenes(),
      ]);

      setTiposUso(tiposUsoData);

      const dataWithImg = await Promise.all(
        dataImg.map(async (d) => {
          try {
            const file = await ImagenesService.getImagenBlobById(d.id);
            const src = URL.createObjectURL(file);
            return { ...d, file, src };
          } catch (e) {
            console.error(`Error al cargar archivo de imagen ${d.id}`, e);
            return { ...d, file: null, src: null };
          }
        })
      );
      setDocumentos(dataWithImg);
    } catch (error) {
      console.error("Error al cargar los datos iniciales:", error);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  return (
    <>
      <div className="d-flex flex-column gap-5">
        <GaleriaDocumentos
          handleShow={handleShow}
          documentos={documentos}
          tiposUso={tiposUso}
          refresh={fetchData}
          setRollo={setRollo}
        />
      </div>
      <ImageForm
        titulo={tituloModal}
        show={show}
        handleClose={handleClose}
        rollo={rollo}
        setRollo={setRollo}
        refresh={fetchData}
      />
    </>
  );
}

function BotonAnnadir({ onClick }) {
  return (
    <div
      className="center d-flex align-items-center justify-content-center"
      style={{
        border: "2px dashed #ccc",
        borderRadius: "var(--bs-card-border-radius)",
        minHeight: "200px",
      }}
    >
      <Button variant="outline-primary" onClick={onClick}>
        {"Agregar +"}
      </Button>
    </div>
  );
}

const GaleriaDocumentos = ({
  handleShow,
  documentos,
  refresh,
  tiposUso,
  setRollo,
}) => {
  return (
    <>
      {tiposUso.map((tipo) => {
        const imagenesFiltradas = documentos.filter(
          (doc) => doc.tipoUsoId === tipo.id
        );
        const esCarousel =
          tipo.nombreSeccion &&
          tipo.nombreSeccion.toLowerCase().includes("carousel");
        return (
          <div key={tipo.id} className="d-flex flex-column gap-5">
            <h1>{tipo.usoDescripcion || "Sección de Documentos"}</h1>
            {esCarousel && imagenesFiltradas.length > 0 && (
              <div className="mb-3">
                <BannerDinamico
                  carrete={imagenesFiltradas}
                  h={tipo.alto ? `${tipo.alto}px` : "17rem"}
                  w={tipo.ancho ? `${tipo.ancho}px` : '35%'}
                />
                
              </div>
            )}
            <Card title={`Gestión de Imágenes: ${tipo.usoDescripcion}`}>
              <div
                className="d-grid gap-4 p-4"
                style={{
                  gridTemplateColumns: "repeat(auto-fill, minmax(350px, 1fr))",
                }}
              >
                {imagenesFiltradas.length > 0 ? (
                  imagenesFiltradas.map((doc) => (
                    <Imagecard
                      key={doc.id}
                      imageData={doc}
                      handleShow={handleShow}
                      refresh={refresh}
                      setRollo={setRollo}
                      alto={tipo.alto}
                      ancho={tipo.ancho}
                    />
                  ))
                ) : (
                  <p>No hay imágenes para este tipo de uso.</p>
                )}
                <BotonAnnadir
                  onClick={() => {
                    setRollo({ tipoUsoId: tipo.id });
                    handleShow(`Agregar a: ${tipo.usoDescripcion}`);
                  }}
                />
              </div>
            </Card>
          </div>
        );
      })}
    </>
  );
};
