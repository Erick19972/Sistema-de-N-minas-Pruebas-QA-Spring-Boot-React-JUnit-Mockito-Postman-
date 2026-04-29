import React, { useEffect, useState, useMemo } from "react";
import { useParams, useNavigate } from "react-router-dom";
import FormField from "@common/FormField";
import Card from "@utilitiesComponents/card/Card";
import { Button, Form } from "react-bootstrap";
import ConceptosOficioService from "@services/nominas/conceptosOficio.service";
import ConceptosService from "@services/nominas/conceptos.service";
import ReglaService from "@services/regla.service";
import ButtonSelector from "@common/ButtonSelector";
import ModalCargaMasiva from "./ModalCargaMasiva";
import ConceptoDetalle from "../Conceptos/ConceptoDetalle";
import { loadHook as loadState } from "@utils/lattice-design";
import Swal from "sweetalert2";
import FormularioPensionAlimenticia from "./FormPensionAlimenticia";
import BusquedaEmpleadoRFC from "./BusquedaEmpleadoRfc";
import BusquedaConcepto from "./BusquedaConcepto";
import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";

const getInitialBeneficiario = () => ({
  id: null,
  esNuevo: true,
  rfc_beneficiario: "",
  banco: "",
  numeroCuenta: "",
  formula: "",
  idRegla: null,
  formulaDescription: "",
  tipoRegla: "",
});

const FormularioConceptosPorOficios = ({
  isMasivo = false,
  empleadosParaCarga = [],
  onCancelMasivo,
}) => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = loadState("useLoader");

  const [formData, setFormData] = useState({
    empleado: "",
    concepto: "",
    oficio: "",
    numOficio: "",
    desde: "",
    hasta: "999999",
    monto: "",
    tipo_calculo: 1,
    beneficiario: getInitialBeneficiario(),
  });

  const [conceptos, setConceptos] = useState([]);
  const [selectedConcepto, setSelectedConcepto] = useState();
  const [showModal, setShowModal] = useState(false);
  const [empleadoSelected, setEmpleadoSelected] = useState("");
  const [conceptoSelected, setConceptoSelected] = useState("");
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.CONCEPTOS_POR_OFICIOS);

  const montoTotalMasivo = useMemo(() => {
    if (
      isMasivo &&
      formData.tipo_calculo === 1 &&
      empleadosParaCarga.length > 0
    ) {
      const montoNumerico = parseFloat(formData.monto) || 0;
      return montoNumerico * empleadosParaCarga.length;
    }
    return 0;
  }, [formData.monto, empleadosParaCarga, isMasivo, formData.tipo_calculo]);

  useEffect(() => {
    const fetchAllConcepts = async () => {
      const conceptosData = await ConceptosService.getConceptosParaOficios();
      const sortedConceptos = conceptosData.sort((a, b) => {
        if (a.tipoConcepto < b.tipoConcepto) return -1;
        if (a.tipoConcepto > b.tipoConcepto) return 1;
        if (a.codigoEstatal < b.codigoEstatal) return -1;
        if (a.codigoEstatal > b.codigoEstatal) return 1;
        return 0;
      });
      setConceptos(sortedConceptos);
    };
    fetchAllConcepts();
  }, []);

  useEffect(() => {
    if (id && !isMasivo && conceptos.length > 0) {
      setIsLoading(true);
      const fetchConceptForEdit = async () => {
        try {
          const concepto =
            await ConceptosOficioService.getConceptoPorOficioById(id);

          const beneficiarioBase = concepto.beneficiario
            ? concepto.beneficiario
            : getInitialBeneficiario();

          let reglaData = {};

          if (concepto.tipo_calculo === 2 && beneficiarioBase.idRegla) {
            try {
              const regla = await ReglaService.getReglaById(
                beneficiarioBase.idRegla
              );
              reglaData = {
                formula: regla.contenidoRegla,
                formulaDescription: regla.descripcion,
                tipoRegla: regla.tipoRegla,
              };
            } catch (err) {
              console.error("Error al cargar la regla del beneficiario:", err);
              Swal.fire(
                "Error",
                "No se pudo cargar la fórmula asociada al beneficiario. Puede que haya sido eliminada.",
                "error"
              );
            }
          }

          setFormData({
            empleado: concepto.empleadoId?.toString() ?? "",
            concepto: concepto.percepcion_id?.toString() ?? "",
            oficio: concepto.oficio ?? "",
            numOficio: concepto.num_oficio ?? "",
            desde: concepto.desde ?? "",
            hasta: concepto.hasta ?? "999999",
            monto: concepto.monto ?? "",
            tipo_calculo: concepto.tipo_calculo ?? 1,
            beneficiario: {
              ...beneficiarioBase,
              ...reglaData,
            },
          });
          const selConcepto = conceptos.find(
            (c) => c.id == concepto.percepcion_id
          );
          if (selConcepto) {
            setSelectedConcepto(selConcepto);
            setConceptoSelected(
              `${selConcepto.codigoEstatal} - ${selConcepto.descripcion}`
            );
          }
        } catch (error) {
          console.error("Error al cargar datos para edición:", error);
        } finally {
          setIsLoading(false);
        }
      };
      fetchConceptForEdit();
    }
  }, [id, isMasivo, conceptos]);

  useEffect(() => {
    if (isMasivo) {
      setEmpleadoSelected(
        `${empleadosParaCarga.length} empleados seleccionados`
      );
    }
  }, [isMasivo, empleadosParaCarga]);

  const handleChange = ({ target }) => {
    const { name, value, type, checked } = target;
    const finalValue = type === "checkbox" ? checked : value;
    const newFormData = { ...formData, [name]: finalValue };

    if (name === "concepto") {
      const selCon = conceptos.find((c) => c.id == value);
      setSelectedConcepto(selCon);
    }
    setFormData(newFormData);
  };

  const handleBeneficiarioChange = (event) => {
    const { name, value } = event.target;
    setFormData((prevState) => ({
      ...prevState,
      beneficiario: {
        ...prevState.beneficiario,
        [name]: value,
      },
    }));
  };

  const handleGuardarClick = () => {
    if (!selectedConcepto) {
      Swal.fire("Atención", "Debe seleccionar un concepto.", "warning");
      return;
    }
    if (selectedConcepto?.id !== 300 && (!formData.desde || !formData.hasta)) {
      Swal.fire(
        "Campos incompletos",
        "Los campos 'Desde' y 'Hasta' son obligatorios.",
        "warning"
      );
      return;
    }

    let confirmText = `¿Desea guardar la incidencia para <strong>${empleadosParaCarga.length} empleados</strong> con el concepto <strong>"${conceptoSelected}"</strong>?`;
    if (formData.tipo_calculo === 1) {
      confirmText += `<br/><br/>El monto total a aplicar será de <strong>${montoTotalMasivo.toLocaleString(
        "es-MX",
        { style: "currency", currency: "MXN" }
      )}</strong>.`;
    }

    Swal.fire({
      title: "Confirmar Guardado Masivo",
      html: confirmText,
      icon: "question",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, guardar",
      cancelButtonText: "Cancelar",
    }).then((result) => {
      if (result.isConfirmed) {
        handleSubmit();
      }
    });
  };

  const handleSubmit = async () => {
    setIsLoading(true);

    let idReglaGuardada = null;
    const { beneficiario, tipo_calculo } = formData;

    if (selectedConcepto?.id === 300 && tipo_calculo === 2) {
      if (
        !formData.beneficiario.formula ||
        !formData.beneficiario.tipoRegla ||
        !formData.beneficiario.formulaDescription
      ) {
        Swal.fire(
          "Campos Incompletos",
          "Para la fórmula del beneficiario, debe completar: Fórmula, Tipo Regla y Descripción de la Fórmula.",
          "warning"
        );
        setIsLoading(false);
        return;
      }

      const payloadRegla = {
        codigoConcepto: "60",
        contenidoRegla: beneficiario.formula,
        descripcion: beneficiario.formulaDescription,
        tipoRegla: beneficiario.tipoRegla,
      };

      try {
        let res;
        if (beneficiario.idRegla) {
          res = await ReglaService.updateRegla(
            beneficiario.idRegla,
            payloadRegla
          );
        } else {
          res = await ReglaService.createRegla(payloadRegla);
        }
        idReglaGuardada = res.id;
      } catch (err) {
        console.error("Error al guardar la regla:", err);
        Swal.fire(
          "Error",
          "No se pudo guardar la regla de la fórmula del beneficiario.",
          "error"
        );
        setIsLoading(false);
        return;
      }
    }

    let beneficiarioParaEnviar = null;
    if (selectedConcepto?.id === 300) {
      beneficiarioParaEnviar = {
        id: beneficiario.id,
        esNuevo: beneficiario.esNuevo,
        rfc_beneficiario: beneficiario.rfc_beneficiario,
        banco: beneficiario.banco,
        numeroCuenta: beneficiario.numeroCuenta,
        idRegla: tipo_calculo === 2 ? idReglaGuardada : null,
      };
    }

    try {
      if (isMasivo) {
        const payloadMasivo = empleadosParaCarga.map((empleado) => {
          return {
            id: "",
            desde: Number(formData.desde) || null,
            hasta: Number(formData.hasta) || null,
            monto: parseFloat(formData.monto) || 0,
            oficio: formData.oficio,
            empleadoId: empleado.numeroEmpleado,
            percepcion_id: selectedConcepto.codigoEstatal,
            tipo_calculo: formData.tipo_calculo,
            num_oficio: formData.numOficio,
          };
        });
        await ConceptosOficioService.createConceptoPorOficioMasivo(
          payloadMasivo
        );
      } else {
        const payload = {
          id: id || null,
          desde: formData.desde,
          hasta: formData.hasta,
          monto: parseFloat(formData.monto) || 0,
          oficio: formData.oficio,
          empleadoId: parseInt(formData.empleado, 10) || 0,
          percepcion_id: parseInt(formData.concepto, 10) || 0,
          tipo_calculo: formData.tipo_calculo,
          num_oficio: formData.numOficio,
          // formula: selectedConcepto?.formulaDescription ?? "",
          beneficiario: beneficiarioParaEnviar,
        };
        // console.log("BENEFICIARIOS--->", beneficiarios);
        // return;
        if (id) {
          await ConceptosOficioService.updateConceptoPorOficio(id, payload);
        } else {
          await ConceptosOficioService.createConceptoPorOficio(payload);
        }
      }

      let swalOptions = {};
      if (selectedConcepto?.id === 300) {
        swalOptions = {
          title: "¡Éxito!",
          html: `
            Incidencia guardada correctamente.
            <br/><br/>
            En caso de que se necesite dar de alta otro beneficiario, 
            hay que dar de alta otra incidencia con el <strong>concepto 60</strong>.
          `,
          icon: "success",
          showConfirmButton: true,
          timer: null,
        };
      } else {
        swalOptions = {
          title: "¡Éxito!",
          text: "Incidencia(s) guardada(s) correctamente.",
          icon: "success",
          showConfirmButton: false,
          timer: 2000,
        };
      }

      Swal.fire(swalOptions).then(() => {
        if (isMasivo && onCancelMasivo) {
          onCancelMasivo();
        } else {
          navigate("/nomina/alta-de-incidencias");
        }
      });
    } catch (err) {
      console.error(err);
      Swal.fire({
        title: `Error al ${id ? "actualizar" : "guardar"} la incidencia`,
        icon: "error",
        showConfirmButton: false,
        timer: 2000,
      });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <>
      <Card
        title={id ? "Editar Alta de Incidencia" : "Nueva Alta de Incidencia"}
      >
        <div className="d-flex row">
          {!isMasivo && (
            <div className="col-5">
              <BusquedaEmpleadoRFC
                onEmpleadoSeleccionado={(empleado) => {
                  setFormData((prev) => ({
                    ...prev,
                    empleado: empleado.idNumeroEmpleado.toString(),
                  }));
                  setEmpleadoSelected(
                    `${empleado.persona.nombre} ${empleado.persona.primerApellido} ${empleado.persona.segundoApellido}`
                  );
                }}
              />
            </div>
          )}
          <div className={isMasivo ? "col-12" : "col-7"}>
            <BusquedaConcepto
              onConceptoSeleccionado={(concepto) => {
                setFormData((prev) => ({
                  ...prev,
                  concepto: concepto.id,
                }));
                setConceptoSelected(
                  `${concepto.codigoEstatal} - ${concepto.codigoFederal} - ${concepto.descripcion}`
                );
                setSelectedConcepto(concepto);
              }}
            />
          </div>
        </div>
        <hr />
        <div className="d-flex row">
          {!isMasivo && (
            <FormField
              label="Empleado"
              name="empleadoSelected"
              type="text"
              placeholder="Nombre del Empleado"
              value={empleadoSelected}
              onChange={(e) => setEmpleadoSelected(e.target.value)}
              classContent="col-6"
              disabled
              required
            />
          )}

          <FormField
            label="Concepto"
            name="concepto"
            value={conceptoSelected}
            onChange={(e) => setConceptoSelected(e.target.value)}
            classContent={isMasivo ? "col-12" : "col-6"}
            disabled
            required
          />
          {selectedConcepto?.id === 300 ? (
            <FormularioPensionAlimenticia
              beneficiario={formData.beneficiario}
              selectedConcepto={selectedConcepto}
              handleBeneficiarioChange={handleBeneficiarioChange}
              desde={formData.desde}
              hasta={formData.hasta}
              tipoCalculo={formData.tipo_calculo}
              monto={formData.monto}
              handleChange={handleChange}
            />
          ) : (
            <>
              <div className="col-12">
                <div className="row">
                  <FormField
                    label="Oficio"
                    name="oficio"
                    placeholder="Nombre del oficio"
                    value={formData.oficio}
                    onChange={handleChange}
                    classContent="col-3 col-md-6 mb-3"
                  />
                  <FormField
                    label="# de Oficio"
                    name="numOficio"
                    placeholder="# del oficio"
                    value={formData.numOficio}
                    onChange={handleChange}
                    classContent="col-3 col-md-6 mb-3"
                  />
                  <FormField
                    label="Desde"
                    name="desde"
                    placeholder="YYYYQQ"
                    value={formData.desde}
                    maxLength={6}
                    onChange={handleChange}
                    classContent="col-3 col-md-6 mb-3"
                    required
                  />
                  <FormField
                    label="Hasta"
                    name="hasta"
                    placeholder="YYYYMM"
                    value={formData.hasta}
                    maxLength={6}
                    onChange={handleChange}
                    classContent="col-3 col-md-6 mb-3"
                    required
                  />
                </div>
              </div>
              <div className="col-4 d-flex align-items-center">
                <ButtonSelector
                  allowDeselect={false}
                  options={[
                    { label: "MONTO", value: 1 },
                    { label: "FÓRMULA", value: 2 },
                  ]}
                  name="tipo_formula"
                  value={formData.tipo_calculo}
                  onChange={(val) =>
                    handleChange({
                      target: { name: "tipo_calculo", value: val },
                    })
                  }
                  required
                />
              </div>

              {formData.tipo_calculo === 1 ? (
                <FormField
                  className="d-flex"
                  label="Monto"
                  name="monto"
                  type="number"
                  placeholder="Monto del concepto"
                  value={formData.monto}
                  onChange={handleChange}
                  classContent="col-6"
                  required
                />
              ) : formData.tipo_calculo === 2 ? (
                <div className="col-6 d-flex flex-column">
                  <Form.Label className="fw-bold">Fórmula:</Form.Label>
                  <span className="fw-bold">
                    {selectedConcepto
                      ? selectedConcepto.formulaDescription ?? "NO HAY FORMULA"
                      : "SELECCIONA UN CONCEPTO"}
                  </span>
                </div>
              ) : null}
            </>
          )}
        </div>

        {isMasivo && formData.tipo_calculo === 1 && montoTotalMasivo > 0 && (
          <div className="mt-3 p-3 bg-light border rounded text-end">
            <span className="text-muted me-2">Monto Total a Aplicar:</span>
            <span className="fw-bold fs-5">
              {montoTotalMasivo.toLocaleString("es-MX", {
                style: "currency",
                currency: "MXN",
              })}
            </span>
          </div>
        )}

        <hr />
        <div className="d-flex justify-content-end mt-3">
          {can("Cargar Documento") && (
            <button
              className="btn me-auto"
              onClick={() => setShowModal(true)}
              disabled={isMasivo}
            >
              Cargar Documento
            </button>
          )}
          {can("Alta Concepto por Oficio") && (
            <button
              className="btn me-3"
              onClick={isMasivo ? handleGuardarClick : handleSubmit}
            >
              {id ? "Actualizar" : "Guardar"}
            </button>
          )}
          <button
            className="btn"
            onClick={
              isMasivo && onCancelMasivo
                ? onCancelMasivo
                : () => navigate("/nomina/alta-de-incidencias")
            }
          >
            Cancelar
          </button>
        </div>
      </Card>

      {selectedConcepto && (
        <Card title="Concepto Seleccionado">
          <ConceptoDetalle concepto={selectedConcepto} />
        </Card>
      )}

      <ModalCargaMasiva show={showModal} onClose={() => setShowModal(false)} />
    </>
  );
};

export default FormularioConceptosPorOficios;
