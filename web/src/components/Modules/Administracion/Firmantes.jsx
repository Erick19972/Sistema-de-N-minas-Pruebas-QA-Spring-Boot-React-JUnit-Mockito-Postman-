import {
  loadHook,
  SharedState,
} from "@utils/lattice-design";
import { useEffect, useState } from "react";
import {
  Button,
  Form,
  Modal,
  Spinner,
} from "react-bootstrap";
import { FaEdit } from "react-icons/fa";
import { FaInfoCircle } from "react-icons/fa";
import { IoDocumentTextOutline } from "react-icons/io5";
import { PiSignatureLight } from "react-icons/pi";
import FirmantesService from "@services/admin-sistema/firmantes";
import LoaderFullWidth from "@common/LoaderFullWidth";

const useTipoDocumentoId = SharedState(null);

export default function Firmantes() {
  const [documentos, setDocumentos] = useState(null);
  const [show, setShow] = useState(false);
  const [modalAction, setModalAction] = useState(null);
  const [firmante, setFirmante] = useState(null);
  const [numFirmas, setNumFirmas] = useState(null);
  const [currentDoc, setCurrentDoc] = useState(null);

  useEffect(() => {
    if (!documentos) {
      FirmantesService.getDocumentos().then(
        (documentosResp) => {
          // setDocumentos(documentosResp);
          console.log(documentosResp);
          const documentosData = documentosResp.map(
            (doc) => {
              return {
                ...doc,
                firmantes: [],
              };
            }
          );

          const firmantesPromises = documentosData.map(
            (doc) => {
              return FirmantesService.getFirmantes(doc.id);
            }
          );

          Promise.all(firmantesPromises).then(
            (firmantesResp) => {
              console.log(firmantesResp);
              firmantesResp.forEach(
                (firmantesData, idx) => {
                  documentosData[idx].firmantes =
                    firmantesData.firmantes;
                }
              );
              setDocumentos(documentosData);
              console.log(documentosData);
            }
          );
          // console.log(firmantesData);
        }
      );
    }
  }, [documentos]);

  return (
    <div style={{ minHeight: "65vh" }}>
      <div className="d-flex gap-2 mb-4">
        <span
          className="text-primary"
          style={{
            marginTop: "-0.35rem",
            fontSize: "1.25rem",
          }}
        >
          <FaInfoCircle />
        </span>
        <p>
          Aquí puedes agregar firmantes a los documentos que
          necesitan ser validados
        </p>
      </div>

      {!documentos && (
        <LoaderFullWidth msg={"Cargando Documentos"} />
      )}

      <div
        className="d-grid w-100 gap-4"
        style={{
          gridTemplateColumns: "1fr 1fr 1fr",
        }}
      >
        {documentos &&
          documentos.map((doc, i) => (
            <Documento
              key={i}
              documento={doc}
              setShow={setShow}
              setModalAction={setModalAction}
              setFirmante={setFirmante}
              setNumFirmas={setNumFirmas}
              setCurrentDoc={setCurrentDoc}
            />
          ))}
      </div>

      <ModalFirmante
        action={modalAction}
        setAction={setModalAction}
        show={show}
        setShow={setShow}
        firmante={firmante}
        setFirmante={setFirmante}
        numFirmas={numFirmas}
        setNumFirmas={setNumFirmas}
        currentDoc={currentDoc}
        setCurrentDoc={setCurrentDoc}
        setDocumentos={setDocumentos}
      />
    </div>
  );
}

function Documento({
  documento,
  setShow,
  setModalAction,
  setFirmante,
  setNumFirmas,
  setCurrentDoc,
}) {
  return (
    <div className="bg-white rounded shadow shadow-sm border border-2 py-4 px-4 pb-4">
      <div
        className="pb-2 mb-1 mt-2"
        style={{ borderBottom: "1px solid gray" }}
      >
        <div className="d-flex w-100 justify-content-between">
          <div
            className="d-flex gap-1 mb-3"
            style={{ maxWidth: "70%" }}
          >
            <h5
              style={{
                fontWeight: 600,
                textDecoration: "underline",
              }}
            >
              {documento.nombreDocumento}
            </h5>
          </div>
          <p style={{ marginTop: "-0.4rem" }}>
            ID: <b>{documento.id}</b>
            <span
              className="ms-1"
              style={{
                fontSize: "1.3rem",
                marginTop: "-0.4rem",
              }}
            >
              <IoDocumentTextOutline />
            </span>
          </p>
        </div>
        <p
          className="mb-1"
          style={{ fontSize: "0.9rem" }}
        >
          Firmas Requeridas:{" "}
          <b>{documento.numFirmasRequeridas}</b>
        </p>
      </div>

      <FirmantesDoc
        setShow={setShow}
        setModalAction={setModalAction}
        firmantes={
          documento.firmantes ? documento.firmantes : []
        }
        setFirmante={setFirmante}
        setNumFirmas={setNumFirmas}
        numFirmas={documento.numFirmasRequeridas}
        documentoId={documento.id}
        documento={documento}
        setCurrentDoc={setCurrentDoc}
      />
    </div>
  );
}

function FirmantesDoc({
  firmantes,
  setShow,
  setModalAction,
  setFirmante,
  setNumFirmas,
  numFirmas,
  documentoId,
  setCurrentDoc,
  documento,
}) {
  const [tipoDocumentoId, setTipoDocumentoId] =
    useTipoDocumentoId();

  return (
    <div>
      <div className="d-flex w-100 justify-content-between my-3">
        <b>Firmantes</b>
      </div>

      <div className="d-flex mb-3 flex-column gap-2">
        {firmantes &&
          firmantes
            .sort((a, b) => a.ordenFirma - b.ordenFirma)
            .map((firmante, idx) => (
              <Firmante
                key={idx}
                data={firmante}
                setShow={setShow}
                setModalAction={setModalAction}
                setFirmante={setFirmante}
                setNumFirmas={setNumFirmas}
                numFirmas={numFirmas}
              />
            ))}
      </div>

      {firmantes.length == 0 && (
        <p className="fs-9 text-center w-75 mx-auto mb-5">
          {"No hay firmantes para este documento"}
        </p>
      )}

      {firmantes != undefined &&
        firmantes.length < numFirmas && (
          <Button
            size="sm"
            className="px-3 py-2"
            onClick={() => {
              setModalAction("agregar");
              setShow(true);
              setTipoDocumentoId(documentoId);
              setNumFirmas(numFirmas);
              setCurrentDoc({
                ...documento,
                firmantes: firmantes,
              });
            }}
          >
            + Agregar
          </Button>
        )}
    </div>
  );
}

function Firmante({
  data,
  setShow,
  setModalAction,
  setFirmante,
  setNumFirmas,
  numFirmas,
}) {
  const [theme] = loadHook("useTheme");

  return (
    <div
      className={`bg-${theme} text-white rounded px-3 py-2 d-flex justify-content-between`}
      onClick={() => {
        setModalAction("editar");
        setShow(true);
        setFirmante(data);
        setNumFirmas(numFirmas);
      }}
    >
      <div className="d-flex gap-2">
        <span
          style={{
            marginTop: "-0.3rem",
            fontSize: "1.3rem",
          }}
        >
          <PiSignatureLight />
        </span>
        <span>{`${data.usuarioNombre} - (${data.ordenFirma})`}</span>
      </div>

      <span style={{ marginTop: "-0.25rem" }}>
        <FaEdit />
      </span>
    </div>
  );
}

const defaultFirmanteForm = {
  usuarioId: null,
  tipoAccionId: null,
  ordenFirma: null,
  documentoId: null,
};

function ModalFirmante({
  action,
  setAction,
  show,
  setShow,
  firmante,
  setFirmante,
  numFirmas,
  setNumFirmas,
  currentDoc,
  setCurrentDoc,
  setDocumentos,
}) {
  const [tipoDocumentoId, setTipoDocumentoId] =
    useTipoDocumentoId();
  const [statusObj, setStatusObj] = useState({
    status: "idle",
    message: null,
  });

  const actions = {
    agregar: {
      title: "Agregar Firmante",
    },
    editar: {
      title: "Editar Firmante",
    },
  };

  const [tiposAccion, setTiposAccion] = useState([]);
  const [nuevoFirmanteForm, setNuevoFirmanteForm] =
    useState({
      usuarioId: 0,
      tipoAccionId: 0,
      ordenFirma: 0,
    });
  const [firmanteForm, setFirmanteForm] = useState(
    defaultFirmanteForm
  );

  useEffect(() => {
    // console.log(firmante);

    FirmantesService.getTiposAccion().then(
      (tiposAccionResp) => {
        const tiposAccionData = tiposAccionResp.map(
          (accion) => {
            return {
              value: accion.id,
              label: accion.nombre,
            };
          }
        );
        setTiposAccion(tiposAccionData);
      }
    );
  }, []);

  const handleHide = () => {
    setShow(false);
    setStatusObj({
      status: "idle",
      message: null,
    });
    setTimeout(() => {
      setFirmante(null);
      setAction(null);
      if (action == "editar") {
        setNumFirmas(null);
      }
      if (action == "agregar") {
        setTipoDocumentoId(null);
      }
    }, 500);
  };

  const handleGuardarCambios = () => {
    if (
      firmanteForm.puesto == "" ||
      firmanteForm.unidad == ""
    ) {
      setStatusObj({
        status: "error",
        message: "Puesto y Unidad son requeridos",
      });
      return;
    }
    // return;
    console.log({
      ...firmanteForm,
      orden: Number(firmanteForm.ordenFirma),
    });
    setStatusObj({
      status: "loading",
      message: null,
    });
    // return;
    FirmantesService.actualizarFirmantes({
      ...firmanteForm,
      orden: Number(firmanteForm.ordenFirma),
    }).then((resp) => {
      console.log(resp);
      setStatusObj({
        status: "success",
        message: "Cambios guardados correctamente",
      });
      setTimeout(() => {
        setDocumentos(null);
        handleHide();
      }, 2000);
    });
  };

  const handleEliminarFirmante = () => {
    console.log(firmante);
    setStatusObj({
      status: "loading",
      message: null,
    });
    FirmantesService.eliminarFirmante(firmante.id).then(
      (resp) => {
        console.log(resp);
        setStatusObj({
          status: "success",
          message: "Firmante eliminado correctamente",
        });
        setTimeout(() => {
          handleHide();
          setDocumentos(null);
        }, 2000);
      }
    );
  };

  const handleAgregarFirmante = (nuevoFirmanteForm) => {
    if (
      nuevoFirmanteForm.puesto == "" ||
      nuevoFirmanteForm.unidad == ""
    ) {
      setStatusObj({
        status: "error",
        message: "Puesto y Unidad son requeridos",
      });
      return;
    }
    setStatusObj({
      status: "loading",
      message: null,
    });
    console.log(nuevoFirmanteForm);
    FirmantesService.agregarFirmante({
      ...nuevoFirmanteForm,
      orden: Number(nuevoFirmanteForm.ordenFirma),
    }).then((resp) => {
      console.log(resp);
      setStatusObj({
        status: "success",
        message: "Firmante agregado correctamente",
      });
      setTimeout(() => {
        handleHide();
        setDocumentos(null);
      }, 2000);
    });
  };

  return (
    <Modal
      show={show}
      size="lg"
      centered
      onHide={handleHide}
      id={"modalFirmantes"}
    >
      <style>
        {`
                    #modalFirmantes .modal-content {
                        width: 50vw;
                    }
                `}
      </style>
      <Modal.Header closeButton>
        <span>{action && actions[action].title}</span>
      </Modal.Header>
      <Modal.Body>
        <h4
          className="mb-3"
          style={{ fontWeight: 700 }}
        >
          {firmante
            ? firmante.usuarioNombre
            : "Nuevo firmante"}
        </h4>

        {firmante && numFirmas && action == "editar" && (
          <FirmanteData
            firmante={firmante}
            tiposAccion={tiposAccion}
            numFirmas={numFirmas}
            action={action}
            firmanteForm={firmanteForm}
            setFirmanteForm={setFirmanteForm}
          />
        )}

        {action == "agregar" && (
          <FirmanteForm
            currentDoc={currentDoc}
            tiposAccion={tiposAccion}
            numFirmas={numFirmas}
            nuevoFirmanteForm={nuevoFirmanteForm}
            setNuevoFirmanteForm={setNuevoFirmanteForm}
          />
        )}

        <div className="mt-4 pt-2 d-flex justify-content-end gap-2 align-items-center">
          {statusObj.status == "loading" && (
            <Spinner animation="border" />
          )}

          {statusObj.status == "success" && (
            <p className="text-success">
              {statusObj.message}
            </p>
          )}

          {statusObj.status == "error" && (
            <p className="text-danger mb-0 me-2">
              {statusObj.message}
            </p>
          )}

          {statusObj.status != "loading" &&
            statusObj.status != "success" && (
              <>
                {action == "editar" && (
                  <>
                    <Button
                      className="bg-secondary py-2"
                      onClick={handleEliminarFirmante}
                    >
                      {"Eliminar Firmante"}
                    </Button>
                    <Button
                      className="py-2"
                      onClick={handleGuardarCambios}
                    >
                      {"Guardar Cambios"}
                    </Button>
                  </>
                )}
                {action == "agregar" && (
                  <Button
                    className="py-2"
                    onClick={() => {
                      handleAgregarFirmante(
                        nuevoFirmanteForm
                      );
                    }}
                  >
                    {"Agregar Firmante"}
                  </Button>
                )}
              </>
            )}
        </div>
      </Modal.Body>
    </Modal>
  );
}

function FirmanteData({
  firmante,
  tiposAccion,
  numFirmas,
  firmanteForm,
  setFirmanteForm,
}) {
  useEffect(() => {
    if (firmante) {
      console.log(firmante);
      setFirmanteForm(firmante);
    }
  }, [firmante]);

  return (
    <div>
      <div
        className="d-grid gap-2"
        style={{
          gridTemplateColumns: "1fr 1fr",
        }}
      >
        <div>
          <label className="fs-8 text-muted">
            {"Puesto"}
          </label>
          <Form.Control
            value={firmanteForm.puesto}
            type="text"
            onChange={(e) => {
              setFirmanteForm({
                ...firmanteForm,
                puesto: e.target.value,
              });
            }}
          />
        </div>
        <div>
          <label className="fs-8 text-muted">
            {"Unidad"}
          </label>
          <Form.Control
            value={firmanteForm.unidad}
            type="text"
            onChange={(e) => {
              setFirmanteForm({
                ...firmanteForm,
                unidad: e.target.value,
              });
            }}
          />
        </div>
      </div>

      <div
        className="mb-5 d-grid gap-3 mt-3"
        style={{
          gridTemplateColumns: "1fr 1fr",
        }}
      >
        {firmanteForm.tipoAccionId && (
          <CustomSelect
            label="Acción"
            value={firmanteForm.tipoAccionId}
            options={tiposAccion}
            onChange={(e) => {
              setFirmanteForm({
                ...firmanteForm,
                tipoAccionId: Number(e.target.value),
                accionNombre: tiposAccion.find(
                  (accion) =>
                    accion.value === Number(e.target.value)
                ).label,
              });
            }}
          />
        )}

        <div>
          <label className="fs-8 text-muted">
            {"Orden"}
          </label>
          <Form.Control
            value={firmanteForm.ordenFirma}
            type="number"
            min={1}
            onChange={(e) => {
              setFirmanteForm({
                ...firmanteForm,
                ordenFirma: e.target.value,
              });
            }}
          />
        </div>
      </div>
    </div>
  );
}

function FirmanteForm({
  tiposAccion,
  numFirmas,
  nuevoFirmanteForm,
  setNuevoFirmanteForm,
  currentDoc,
}) {
  const [usuarios, setUsuarios] = useState([]);
  const [tipoDocumentoId, setTipoDocumentoId] =
    useTipoDocumentoId();
  const firmantesIDs = currentDoc.firmantes.map(
    (firmante) => firmante.usuarioId
  );
  // console.log(firmantesIDs);

  useEffect(() => {
    console.log(currentDoc.firmantes);
    FirmantesService.getUsuarios().then((usuariosResp) => {
      const usuariosData = usuariosResp.map((usuario) => ({
        ...usuario,
        value: usuario.id,
        label: usuario.nombre,
      }));
      setUsuarios(usuariosData);
      setNuevoFirmanteForm({
        ...defaultUsuarioForm,
        usuarioId: usuariosData[0].value,
        tipoAccionId: tiposAccion[0].value,
        ordenFirma: 1,
        accionNombre: tiposAccion[0].label,
        tipoDocumentoId: tipoDocumentoId,
        usuarioNombre: usuariosData[0].nombre,
        usuarioRfc: usuariosData[0].rfc,
      });
      console.log(usuariosData);
    });
  }, []);

  return (
    <div className="w-100">
      {usuarios.length == 0 && (
        <LoaderFullWidth msg={"Cargando Usuarios"} />
      )}

      {usuarios.length > 0 && (
        <CustomSelect
          className="mb-2"
          label="Usuario"
          value={nuevoFirmanteForm.usuarioId}
          options={usuarios}
        //   options={usuarios.filter(
        //     (usuario) =>
        //       !firmantesIDs.includes(usuario.value)
        //   )}
          onChange={(e) => {
            setNuevoFirmanteForm({
              ...nuevoFirmanteForm,
              usuarioId: Number(e.target.value),
              usuarioNombre: usuarios.find(
                (usuario) =>
                  usuario.value === Number(e.target.value)
              ).nombre,
              usuarioRfc: usuarios.find(
                (usuario) =>
                  usuario.value === Number(e.target.value)
              ).rfc,
            });
          }}
        />
      )}

      <div
        className="mb-5 d-grid gap-3"
        style={{
          gridTemplateColumns: "1fr 1fr",
        }}
      >
        {usuarios.length > 0 &&
          tiposAccion.length > 0 &&
          numFirmas > 0 && (
            <>
              <div>
                <label className="fs-8 text-muted">
                  {"Puesto"}
                </label>
                <Form.Control
                  placeholder="Escribe aquí"
                  type="text"
                  value={nuevoFirmanteForm.puesto}
                  onChange={(e) => {
                    setNuevoFirmanteForm({
                      ...nuevoFirmanteForm,
                      puesto: e.target.value,
                    });
                  }}
                />
              </div>

              <div>
                <label className="fs-8 text-muted">
                  {"Unidad"}
                </label>
                <Form.Control
                  placeholder="Escribe aquí"
                  type="text"
                  value={nuevoFirmanteForm.unidad}
                  onChange={(e) => {
                    setNuevoFirmanteForm({
                      ...nuevoFirmanteForm,
                      unidad: e.target.value,
                    });
                  }}
                />
              </div>

              <CustomSelect
                label="Tipo de acción"
                value={nuevoFirmanteForm.tipoAccionId}
                options={tiposAccion}
                onChange={(e) => {
                  setNuevoFirmanteForm({
                    ...nuevoFirmanteForm,
                    tipoAccionId: Number(e.target.value),
                    accionNombre: tiposAccion.find(
                      (accion) =>
                        Number(accion.value) ===
                        Number(e.target.value)
                    ).label,
                  });
                }}
              />

              <div>
                <label className="fs-8 text-muted">
                  {"Orden"}
                </label>
                <Form.Control
                  value={nuevoFirmanteForm.ordenFirma}
                  type="number"
                  min={1}
                  onChange={(e) => {
                    setNuevoFirmanteForm({
                      ...nuevoFirmanteForm,
                      ordenFirma: Number(e.target.value),
                    });
                  }}
                />
              </div>
            </>
          )}
      </div>
    </div>
  );
}

const CustomSelect = ({
  label,
  value,
  options,
  onChange,
  className,
}) => {
  return (
    <div
      className={`d-flex flex-column gap-1 ${className}`}
    >
      <label className="fs-8 text-muted">{label}</label>
      <Form.Select
        value={value}
        onChange={onChange}
      >
        {options.map((option, idx) => (
          <option
            key={idx}
            value={option.value}
          >
            {option.label}
          </option>
        ))}
      </Form.Select>
    </div>
  );
};

const defaultUsuarioForm = {
  notificar: false,
  usoFirma: "CIEGO",
  id: null,
  tipoDocumentoId: null,
  accionNombre: null,
  ordenFirma: null,
  usuarioId: null,
  usuarioNombre: null,
  usuarioRfc: null,
  puesto: "",
  unidad: "",
};
