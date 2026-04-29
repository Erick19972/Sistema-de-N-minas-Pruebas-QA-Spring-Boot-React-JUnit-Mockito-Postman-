import TableContainer from "@common/TableContainer";
import BusquedaEmpleadoRFC from "@modulesComponents/Nomina/ConceptosPorOficios/BusquedaEmpleadoRfc";
import DocumentService from "@services/document.service";
import DocumentosAdicionalesService from "@services/documentosAdicionales.service";
import TramiteService from "@services/tramite.service";
import Card from "@utilitiesComponents/card/Card";
import { loadHook as loadState } from "@utils/lattice-design";
import { useEffect, useState } from "react";
import { Badge, Button } from "react-bootstrap";
import { useNavigate } from "react-router-dom";
import Swal from "sweetalert2";
import FileInput from "@common/FileInput";
import FileCard from "@common/FileCard";

const FormularioConstanciaNoAdeudo = () => {
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  const [empleadoSelected, setEmpleadoSelected] = useState();
  const [hasConstancia, setHasConstancia] = useState(false);
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
   fecha: new Date().toLocaleDateString('es-MX'),
    nombre: "—",
    filiacion: "—",
    cct: "—",
    region: "—",
    motivo: "",
    integro: "No",
  });
  const [agregarConvenio, setAgregarConvenio] = useState(false);
  const [archivoConvenio, setArchivoConvenio] = useState(null);
  const [isEditingFile, setIsEditingFile] = useState(false);
  const [cuentaConConvenio, setCuentaConConvenio] = useState(false);

  const hayDemasias = (empleadoSelected?.conceptosDemasia?.length ?? 0) > 0;
  const handleGenerarPdf = async () => {
    if (!empleadoSelected) {
      Swal.fire(
        "Selecciona un empleado",
        "Debes elegir un empleado antes de generar la constancia.",
        "warning"
      );
      return;
    }
    if (!formData.motivo || !formData.motivo.trim()) { 
      Swal.fire(
        "Falta el Motivo",
        "Por favor, escribe el motivo de la constancia antes de generarla.",
        "warning"
      );
      return; 
    }

    let pdfUrl;
    try {
      setIsLoading(true);
      const datosFinalesPdf = { ...formData };
      datosFinalesPdf.cct = empleadoSelected.cct || "—";
      datosFinalesPdf.integro = cuentaConConvenio ? "Sí" : "No";
      
      const pdf = await DocumentService.generateNoAdeudoPdfDemo(
        empleadoSelected,
        datosFinalesPdf,
        cuentaConConvenio
      );

      setIsLoading(false);

      if (!pdf) {
        throw new Error("No se generó el PDF");
      }

      pdfUrl = URL.createObjectURL(pdf);

      const result = await Swal.fire({
        title: "Constancia de No Adeudo",
        html: `<div><iframe src="${pdfUrl}" style="width:100%;height:65vh;border:0;"></iframe></div>`,
        width: "65vw",
        showCancelButton: true,
        confirmButtonText: "Generar Trámite",
        cancelButtonText: "Continuar",
        allowOutsideClick: false,
        didClose: () => {
          if (pdfUrl) URL.revokeObjectURL(pdfUrl);
        },
      });

      if (result.isConfirmed) {
        setIsLoading(true);
        await TramiteService.createTramite({
          tipoTramiteId: 56,
          numeroEmpleadoId: empleadoSelected.idNumeroEmpleado,
          conOrden: false,
          conVacante: false,
        }).then(async (response) => {
          const idTramiteEmpleado = response.id;
          const formData = new FormData();
          formData.append("file", pdf);
          formData.append("rfc", response.idEmpleado.persona.rfc);
          formData.append("id_tramite_empleado", response.id);
          formData.append("tipo_documento_id", 42);
          formData.append(
            "id_registro_empleado",
            empleadoSelected.idNumeroEmpleado
          );
          await DocumentService.saveDocument(formData).then(async() => {
            try {
              await TramiteService.updateTramiteStatus(
                idTramiteEmpleado,
                "FIRMA_ELECTRONICA"
              );
            } catch (err) {
              console.error("Error al actualizar el estatus a FIRMA_ELECTRONICA:", err);
            }
            setIsLoading(false);
            Swal.fire({
              title: "Exitoso",
              text: "Tramite creado exitosamente",
              icon: "success",
              showConfirmButton: false,
              timer: 2000,
            }).then(() => {
              navigate("/firma-electronica-ui");
            });
          });
        });
      }
    } catch (err) {
      setIsLoading(false);
      Swal.fire({
        icon: "error",
        title: "No se pudo generar la constancia",
        text: err?.message || "Intenta de nuevo.",
      });
    } finally {
      if (pdfUrl) URL.revokeObjectURL(pdfUrl);
    }
  };

  const handleSubmitConvenio = async (file) => {
    const formDataConvenio = new FormData();
    formDataConvenio.append(
      "idNumeroEmpleado",
      empleadoSelected.idNumeroEmpleado
    );
    formDataConvenio.append("numeroEmpleado", empleadoSelected.numeroEmpleado);
    formDataConvenio.append("tipoDocumentoId", 63);
    formDataConvenio.append("monto", 0);
    formDataConvenio.append("usuarioCargaId", usuarioSIAPSEZ.id);
    formDataConvenio.append("archivo", file);

    setIsLoading(true);
    try {
      await DocumentosAdicionalesService.createDocumentoAdicional(
        formDataConvenio
      );
      await fetchConvenio();
      setIsLoading(false);
      setIsEditingFile(false);
      Swal.fire(
        "Guardado",
        "El convenio ha sido guardado correctamente.",
        "success"
      );
    } catch (err) {
      setIsLoading(false);
      console.error(err);
      Swal.fire("Error", "No se pudo guardar el convenio.", "error");
    }
  };

  const handleDelete = async () => {
    setIsLoading(true);
    await DocumentosAdicionalesService.deleteDocumentoAdicional(
      archivoConvenio.id
    ).then(() => {
      setIsLoading(false);
      Swal.fire({
        title: "Convenio eliminado!",
        text: "El convenio ha sido eliminado correctamente.",
        icon: "success",
        timer: 2000,
        showConfirmButton: false,
      });
      setArchivoConvenio(null);
      setCuentaConConvenio(false);
      setIsEditingFile(true);
    });
  };

  const fetchConvenio = async () => {
    setArchivoConvenio(null);
    setCuentaConConvenio(false);
    setAgregarConvenio(false);
    setIsEditingFile(false);

    try {
      const data =
        await DocumentosAdicionalesService.getDocumentoAdicionalByIdEmpleadoAndTipoArchivo(
          empleadoSelected.idNumeroEmpleado,
          63
        );
      if (data && data.length > 0) {
        const file =
          await DocumentosAdicionalesService.getFileByIdEmpleadoAndTipoArchivo(
            empleadoSelected.idNumeroEmpleado,
            63
          );
        if (file) {
          setArchivoConvenio({ ...data[0], file });
          setAgregarConvenio(true);
          setCuentaConConvenio(true);
        }
      } 
      // else {
      //   setIsEditingFile(true);
      // }
    } catch (error) {
      console.error("Error al buscar el convenio:", error);
      // setIsEditingFile(true);
    }
  };

  useEffect(() => {
    if (empleadoSelected) {
      fetchConvenio();
    }
  }, [empleadoSelected]);

  return (
    <>
      <Card title="Constancia de No Adeudo">
        <div className="row d-flex">
          <div className="col-5">
            <BusquedaEmpleadoRFC
              onEmpleadoSeleccionado={(empleado) => {
                setEmpleadoSelected(empleado);
                console.log(empleado);
              }}
            />
          </div>
        </div>

        {empleadoSelected && (
          <>
            <div className="card px-3 py-4 mb-4">
              <div className="row text-center">
                <div className="col-md-4 mb-3">
                  <strong>RFC:</strong>
                  <div>{empleadoSelected.persona?.rfc || "—"}</div>
                </div>
                <div className="col-md-4 mb-3">
                  <strong>NOMBRE:</strong>
                  <div>
                    {`${empleadoSelected.persona?.nombre || ""} ${
                      empleadoSelected.persona?.primerApellido || ""
                    } ${empleadoSelected.persona?.segundoApellido || ""}`}
                  </div>
                </div>
                <div className="col-md-4 mb-3">
                  <strong>NUM. EMP.:</strong>
                  <div>{empleadoSelected.numeroEmpleado || "—"}</div>
                </div>
                <div className="col-md-12 mb-2">
                  <strong>C.T.:</strong>
                  <div>{empleadoSelected.cct}</div>
                </div>
              </div>
            </div>

            <TableContainer
              title="Historial de Plazas"
              tableHeads={[
                "Código de Pago",
                "Unidad",
                "Sub Unidad",
                "Clave Federal",
                "Horas",
                "Nivel de Sueldo",
                "Motivo",
                "Estatus",
              ]}
            >
              {empleadoSelected.historicoPlazas &&
              empleadoSelected.historicoPlazas.length > 0 ? (
                empleadoSelected.historicoPlazas.map((plaza, index) => (
                  <tr key={index}>
                    <td className="text-center">{plaza.cod ?? "-"}</td>
                    <td className="text-center">{plaza.unidad ?? "-"}</td>
                    <td className="text-center">{plaza.subUnidad ?? "-"}</td>
                    <td className="text-center">{plaza.cvefed ?? "-"}</td>
                    <td className="text-center">{plaza.horas ?? "-"}</td>
                    <td className="text-center">{plaza.nivel_sueldo ?? "-"}</td>
                    <td className="text-center">{plaza.motivo ?? "-"}</td>
                    <td className="text-center">
                      <Badge
                        bg={
                          plaza.estatus === "Activo"
                            ? "success"
                            : plaza.estatus === "Inactivo"
                            ? "secondary"
                            : "dark"
                        }
                      >
                        {plaza.estatus ?? "Sin estatus"}
                      </Badge>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="8" className="text-center">
                    No se encontraron plazas en el histórico
                  </td>
                </tr>
              )}
            </TableContainer>

            <TableContainer
              title="Conceptos en Demasía Detectados"
              tableHeads={[
                "Plaza",
                "Cheque",
                "Quincena Inicio",
                "Quincena Fin",
                "Estatus",
                "Importe",
              ]}
            >
              {(() => {
                const conceptos = empleadoSelected?.conceptosDemasia ?? [];

                const formatCell = (v) => (v ?? v === 0 ? String(v) : "—");
                const formatCurrency = (val) => {
                  const n = Number(val);
                  return Number.isFinite(n)
                    ? n.toLocaleString("es-MX", {
                        style: "currency",
                        currency: "MXN",
                      })
                    : "—";
                };

                if (!conceptos.length) {
                  return (
                    <tr>
                      <td colSpan="6" className="text-center text-muted">
                        <em>No se detectaron conceptos en demasía</em>
                      </td>
                    </tr>
                  );
                }
                return (
                  <>
                    {conceptos.map((pago, index) => (
                      <tr
                        key={
                          pago?.id ??
                          `${pago?.plazaId}-${pago?.cheque}-${index}`
                        }
                      >
                        <td className="text-center">
                          {formatCell(pago?.plazaId)}
                        </td>
                        <td className="text-center">
                          {formatCell(pago?.cheque)}
                        </td>
                        <td className="text-center">
                          {formatCell(pago?.desde)}
                        </td>
                        <td className="text-center">
                          {formatCell(pago?.hasta)}
                        </td>
                        <td className="text-center">
                          {pago?.status ?? "Sin estatus"}
                        </td>
                        <td className="text-center">
                          {formatCurrency(pago?.monto)}
                        </td>
                      </tr>
                    ))}
                  </>
                );
              })()}
            </TableContainer>

            {hayDemasias && (
              <>
                <div className="my-3 text-center">
                  <div className="form-check d-flex justify-content-center mb-2">
                    <input
                      id="chk-convenio"
                      type="checkbox"
                      className="form-check-input me-2"
                      checked={agregarConvenio}
                      disabled={!!archivoConvenio}
                      onChange={(e) => {
                        const checked = e.target.checked;
                        setAgregarConvenio(checked);
                        if (checked) {
                          setIsEditingFile(true);
                        } else {
                          setIsEditingFile(false);
                        }
                      }}
                    />
                    <label className="form-check-label" htmlFor="chk-convenio">
                      Adjuntar archivo de convenio (PDF)
                    </label>
                  </div>
                  {agregarConvenio && (
                    <div className="d-flex justify-content-center mt-2">
                      {!isEditingFile ? (
                        archivoConvenio && (
                          <div className="w-40">
                            <FileCard
                              file={archivoConvenio}
                              fileNameText={`Convenio_${empleadoSelected.persona?.rfc}.pdf`}
                              documentType="Archivo de Convenio"
                              onReplace={() => setAgregarConvenio(true)}
                              deleteFunction={handleDelete}
                              withoutValidateButton
                              withoutReplaceButton
                              withoutRejectButton
                            />
                          </div>
                        )
                      ) : (
                        <FileInput
                          currentFile={archivoConvenio}
                          saveText="Guardar Constancia"
                          onSave={handleSubmitConvenio}
                        />
                      )}
                    </div>
                  )}
                </div>
                {!agregarConvenio && (
                  <p className="text-center text-muted mt-2"></p>
                )}
              </>
            )}

            {(!hayDemasias || archivoConvenio) && (
              <>
                <div className="row mb-3">
                  <div className="col-md-12">
                    <label htmlFor="motivoInput" className="form-label">
                      <strong>Motivo de la Constancia:</strong>
                    </label>
                    <textarea
                      id="motivoInput"
                      className="form-control"
                      rows={3}
                      value={formData.motivo}
                      onChange={(e) => {
                        setFormData({
                          ...formData,
                          motivo: e.target.value,
                        });
                      }}
                      placeholder="Escribe el motivo del trámite..."
                    />
                  </div>
                </div>
                <div className="d-flex justify-content-center mt-4">
                  <Button onClick={handleGenerarPdf}>
                    {cuentaConConvenio
                      ? "GENERAR CONSTANCIA DE NO ADEUDO (CON CONVENIO)"
                      : "GENERAR CONSTANCIA DE NO ADEUDO"}
                  </Button>
                </div>
              </>
            )}
          </>
        )}
      </Card>
    </>
  );
};

export default FormularioConstanciaNoAdeudo;
