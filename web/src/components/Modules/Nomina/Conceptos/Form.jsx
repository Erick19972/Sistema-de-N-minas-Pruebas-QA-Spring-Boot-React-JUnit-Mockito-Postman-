import ButtonSelector from "@common/ButtonSelector";
import FormField from "@common/FormField";
import ConceptosService from "@services/nominas/conceptos.service";
import Card from "@utilitiesComponents/card/Card";
import React, { useState, useEffect } from "react";
import { useNavigate, useParams } from "react-router-dom";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";
import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import ReglaService from "@services/regla.service";
// import HelpHint from "@common/Helphint"; // ⬅️ eliminado
import "./FormularioConceptos.css";
import EditorFormulaModal from "./EditorFormulaModal";
import CodeEditor from "../../../ui/CodeEditor";
import { Offcanvas, Button } from "react-bootstrap"; // ⬅️ agregado
import { TiDocumentText } from "react-icons/ti";

/* ——— Contenido de ayuda (Markdown como texto) ——— */
const SPEL_DOC_MD = `# 📖 Documentación de Variables y Funciones en SpEL

Describe las variables y funciones registradas en el motor de cálculo de nómina que están disponibles en expresiones **SpEL (Spring Expression Language)**.  

---

## 🔹 Datos del modelo o tipo de plaza

| Variable | Descripción |Fuente de Datos|
|----------|-------------|-------------|
| \`P_MODELO\` | Identificador del modelo de plaza en el contexto SpEL. |Se obtiene del campo **\`modelo_id\`** de la tabla **\`nomina_motor_cat_puesto\`**. El modelo de puesto se obtiene relacionando la plaza del empleado con el catálogo de puestos, a través de las tablas **\`nomina_motor_plazas\`**, **\`nomina_motor_empleado_plazas\`** y **\`nomina_motor_cat_puesto\`** (nomina_motor_plazas e, nomina_motor_empleado_plazas emmp ON e.id = emmp.plaza_id , nomina_motor_cat_puesto nmcp ON e.puesto_id = nmcp.id).|
| \`P_TIPO_MODELO\` | Tipo de modelo de plaza en el contexto SpEL. |Se obtiene del campo **\`tipo_modelo\`** de la tabla **\`nomina_motor_cat_puesto\`**. El modelo de puesto se obtiene relacionando la plaza del empleado con el catálogo de puestos, a través de las tablas **\`nomina_motor_plazas\`**, **\`nomina_motor_empleado_plazas\`** y **\`nomina_motor_cat_puesto\`** (nomina_motor_plazas e, nomina_motor_empleado_plazas emmp ON e.id = emmp.plaza_id , nomina_motor_cat_puesto nmcp ON e.puesto_id = nmcp.id).|
| \`P_ANIO_SERVICIO\` | Años de servicio del empleado (usado en cálculos como prima vacacional). |Se obtiene a partir del campo **\`fecha_alta\`** de la tabla **\`empleado\`**. Se realiza un calculo devolviendo los años de servicio del empleado; si no hay fecha de alta, devuelve 0.|

---

## 🔹 Prefijos para percepciones y deducciones por código estatal

### Descripción
El **PREFIX** representa el identificador de una percepción y/o deducción utilizada en las fórmulas de nómina.

### Reglas de Validación
- El **PREFIX** debe existir en la tabla **\`nomina_motor_percepciones\`**, dentro del campo **\`codigo_estatal\`**.  
- Puede corresponder a un código estatal de tipo **PERCEPCIÓN** y/o **DEDUCCIÓN**.

### Comportamiento en Caso de Error
- Si se invoca un código estatal–tipo (**PERCEPCIÓN/DEDUCCIÓN**) inexistente, la fórmula generará un **error de cálculo**.

| Variable / Prefijo | Descripción |
|--------------------|-------------|
| \`P_CONCEP_EST_PREFIX\` | Prefijo para percepciones por código estatal. Ejemplo: \`P_CONCEP_EST_<codigoEstatal>\`. |
| \`P_CONCEP_EST_SIN_PLAN_PREFIX\` | Prefijo para percepciones estatales **sin plan**. Ejemplo: \`P_CONCEP_EST_SIN_PLAN_<codigoEstatal>\`. |
| \`P_CONCEP_EST_DEDUCCION_PREFIX\` | Prefijo para deducciones por código estatal. Ejemplo: \`P_CONCEP_EST_DEDUCCION_<codigoEstatal>\`. |

---

## 🔹 Totales acumulados

| Variable | Descripción |
|----------|-------------|
| \`P_TOTAL_PERCEPCIONES_ACUMULADO\` | Total acumulado de percepciones gravables (plan). |
| \`P_TOTAL_DEDUCCIONES_ACUMULADO\` | Total acumulado de deducciones (plan). |

---

## 🔹 Factores y porcentajes

| Variable | Descripción |Fuente de Datos|
|----------|-------------|-------------|
| \`P_FACTOR_EMPLEADO_ISSSTEZAC\` | Factor porcentual de aportación ISSSTEZAC por empleado. |Se obtiene a partir del campo **\`id_issstezac\`** de la tabla **\`empleado\`**. Dicho campo se relaciona con la tabla **\`regimen_issstezac\`**. Si no existe relación con la tabla **\`regimen_issstezac\`**, el valor se toma del parámetro de nómina: **\`DEFAULT_PORCENTAJE_CONCEPTO_ESTATAL_DEDUCCION_ISSSTEZAC\`** almacenado en la tabla **\`nomina_motor_parametro\`**|

---

## 🔹 Variables habilitadas después del cálculo de ISR

| Variable | Descripción |
|----------|-------------|
| \`P_TABULARES_PLAN\` | Total de percepciones por tabulador **con plan**. |
| \`P_TABULARES_SIN_PLAN\` | Total de percepciones por tabulador **sin plan**. |
| \`P_ISR_PLAN\` | Monto de ISR calculado **con plan**. |
| \`P_ISR_SIN_PLAN\` | Monto de ISR calculado **sin plan**. |
| \`P_TOTAL_PERCEPCIONES_ISSSTEZAC\` | Total de percepciones sujetas a retención ISSSTEZAC. |
| \`P_TOTAL_PERCEPCIONES_GRAVABLES\` | Total de percepciones **gravables con plan** para deducciones. |
| \`P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN\` | Total de percepciones **gravables sin plan** para deducciones. |
| \`P_TABLA_ISR_MENSUAL\` | Representación de la tabla ISR mensual. |
| \`P_TABLA_ISR_ANUAL\` | Representación de la tabla ISR anual. |

---

## 🔹 Funciones disponibles en SpEL

| Función | Firma esperada | Descripción |
|---------|----------------|-------------|
| \`fnDividir\` | \`BigDecimal fnDividir(BigDecimal dividendo, BigDecimal divisor)\` | Realiza una división segura entre dos \`BigDecimal\` evitando divisiones por cero. |
| \`fnCalcularIsr\` | \`BigDecimal fnCalcularIsr(BigDecimal ingreso, List<NominaMotorConfigIsrDTO> tablaIsr)\` | Calcula el ISR para un ingreso bruto dado, según la tabla ISR proporcionada. |
| \`fnBrutoDesdeNetoIsr\` | \`BigDecimal fnBrutoDesdeNetoIsr(BigDecimal netoDeseado, List<NominaMotorConfigIsrDTO> tablaIsr)\` | Estima el ingreso bruto requerido para alcanzar un ingreso neto deseado considerando la tabla ISR. Se utiliza los parametros \`P_TABLA_ISR_MENSUAL\` o \`P_TABLA_ISR_ANUAL\` |

**Ejemplo de uso en una regla SpEL:**
\`\`\`spel
// Percepciones gravables mensual del tabulador sin plan 
#P_GRAVABLE_SIN_PLAN_MENSUAL = #P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN * 2

// Se divide el concepto 2D entre 182.5(365 dias entre 2) y se multiplica por 30.4
#P2D_MENSUAL = #fnDividir(#P_CONCEP_EST_2D,182.5,4) * 30.4

// Sumatoria de percepciones gravables mensuales, mas el calculo 2D
#GRAVABLE_SIN_PLA_2D = #P_GRAVABLE_SIN_PLAN_MENSUAL + #P2D_MENSUAL

// Se obtiene ISR de las percepciones gravables mensual
#ISR_SIN_PLAN = #fnCalcularIsr(#P_GRAVABLE_SIN_PLAN_MENSUAL, #P_TABLA_ISR_MENSUAL)

// Se obtiene ISR de las percepciones gravables mensual, mas calculo de concepto 2D
#ISR_SIN_PLAN_2D = #fnCalcularIsr(#GRAVABLE_SIN_PLA_2D , #P_TABLA_ISR_MENSUAL)

//Se resta el ISR SIN PLAN - ISR SIN PLAN mas calculo de concepto 2D
#DIF_ISR = #ISR_SIN_PLAN_2D - #ISR_SIN_PLAN 

//Se obtiene el cociente  dividiendo la dif de ISR entre el calculo del concepto 2D
#COCIENTE = #fnDividir(#DIF_ISR , #P2D_MENSUAL ,4) 

//Se multiplica el concepto 2D por el cociente 
#P_CONCEP_EST_2D * #COCIENTE
\`\`\`
`;

const FormularioConceptos = () => {
  const { id } = useParams();
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.CREAR_CONCEPTO);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const navigate = useNavigate();
  const [useCodeEditor, setUseCodeEditor] = useState(true);
  const [editorModal, setEditorModal] = useState({
    show: false,
    editorKey: null,
    title: "",
  });

  // ⬅️ estado para Offcanvas (ayuda)
  const [showHelp, setShowHelp] = useState(false);

  const [formData, setFormData] = useState({
    tipoConcepto: "P",
    tipo: "",
    codigoEstatal: "",
    codigoFederal: "",
    descripcion: "",
    formulaDescription: "",
    ordenEjecucion: "",
    idRegla: null,
    tipoRegla: "",
    tipoCalculo: "formula",
    formula: "",
    montoOficio: "",
    visibleRecibo: false,
    isr: "",
    isrValue: "",
    sdi: "",
    sdiValue: "",
    esPiramidal: null,
    periodicidad: "QUINCENAL",
    tipoTablaIsr: "",
    tipoTabulador: "",
    isstezac: false,
    valorReferenciaEconomica: "",
    descuentoTerceros: false,
    esAgrupado: "No",
    isrPersonalizadoFormula: "",
    isrPersonalizadoFormulaDescription: "",
    idReglaIsrPersonalizado: null,
    tipoReglaIsrPersonalizado: "",
  });

  const fetchConcepto = async () => {
    try {
      const conceptoData = await ConceptosService.getConceptoById(id);
      let data = { ...conceptoData };
      console.log("1. DATOS DE CONCEPTO PARA EDITAR---->", conceptoData);
      if (data.idRegla) {
        try {
          const reglaData = await ReglaService.getReglaById(data.idRegla);
          data.formula = reglaData.contenidoRegla || "";
          data.formulaDescription = reglaData.descripcion || "";
          data.tipoRegla = reglaData.tipoRegla || "";
        } catch (ruleError) {
          console.error("No se pudo obtener la regla principal:", ruleError);
        }
      }

      if (data.idReglaIsrPersonalizado) {
        try {
          const reglaIsrData = await ReglaService.getReglaById(
            data.idReglaIsrPersonalizado
          );
          data.isrPersonalizadoFormula = reglaIsrData.contenidoRegla || "";
          data.isrPersonalizadoFormulaDescription =
            reglaIsrData.descripcion || "";
          data.tipoReglaIsrPersonalizado = reglaIsrData.tipoRegla || "";
        } catch (ruleError) {
          console.error(
            "No se pudo obtener la regla de ISR personalizado:",
            ruleError
          );
        }
      }

      setFormData((prev) => ({
        ...prev,
        ...data,
        periodicidad: data.periodicidad || "QUINCENAL",
        esAgrupado: data.esAgrupado ? "Si" : "No",
        esPiramidal: data.esPiramidal?.toString() || null,
        ordenEjecucion: data.ordenEjecucion?.toString() || "",
        isr: data.isrPersonalizado
          ? "isrPersonalizado"
          : data.isrGravable
          ? "gravable"
          : data.isrExento
          ? "exento"
          : data.isrParcial
          ? "parcial"
          : "",
        sdi: data.sdiIntegra
          ? "integra"
          : data.sdi_no_integra
          ? "noIntegra"
          : data.sdiParcial
          ? "parcial"
          : "",
      }));
    } catch (error) {
      console.error("Error al obtener concepto:", error);
      Swal.fire("Error", "No se pudo cargar el concepto.", "error");
    }
  };

  const handleChange = ({ target: { name, value, type, checked } }) => {
    const parsedValue = type === "checkbox" ? checked : value;
    if (
      name === "tipoCalculo" &&
      value === "oficio" &&
      formData.tipoCalculo === "formula"
    ) {
      if (
        formData.formula ||
        formData.tipoRegla ||
        formData.formulaDescription
      ) {
        Swal.fire({
          title: "¿Descartar cambios de la fórmula?",
          text: "Al cambiar a 'Monto por oficio', se perderán los datos que has ingresado en la fórmula.",
          icon: "warning",
          showCancelButton: true,
          confirmButtonText: "Sí, descartar cambios",
          cancelButtonText: "Cancelar",
        }).then((result) => {
          if (result.isConfirmed) {
            setFormData((prev) => ({
              ...prev,
              tipoCalculo: value,
              formula: "",
              tipoRegla: "",
              formulaDescription: "",
            }));
          }
        });
        return;
      }
    }
    if (
      name === "isr" &&
      value !== "isrPersonalizado" &&
      formData.isr === "isrPersonalizado"
    ) {
      if (
        formData.isrPersonalizadoFormula ||
        formData.tipoReglaIsrPersonalizado ||
        formData.isrPersonalizadoFormulaDescription
      ) {
        Swal.fire({
          title: "¿Descartar cambios de ISR Personalizado?",
          text: "Se perderán los datos que has ingresado en la fórmula de ISR Personalizado.",
          icon: "warning",
          showCancelButton: true,
          confirmButtonText: "Sí, descartar cambios",
          cancelButtonText: "Cancelar",
        }).then((result) => {
          if (result.isConfirmed) {
            setFormData((prev) => ({
              ...prev,
              isr: value,
              isrPersonalizadoFormula: "",
              tipoReglaIsrPersonalizado: "",
              isrPersonalizadoFormulaDescription: "",
              esAgrupado: value === "gravable" ? prev.esAgrupado : "No",
            }));
          }
        });
        return;
      }
    }
    setFormData((prev) => {
      const newState = {
        ...prev,
        [name]: parsedValue,
      };
      if (name === "isr") {
        if (value !== "gravable" && value !== "isrPersonalizado") {
          newState.esAgrupado = "No";
        }
      }
      return newState;
    });
  };

  const handleSubmit = async () => {
    if (formData.tipoCalculo === "formula" && formData.tipo !== "TABULAR") {
      if (
        !formData.formula ||
        !formData.tipoRegla ||
        !formData.formulaDescription
      ) {
        Swal.fire(
          "Campos Incompletos",
          "Para el cálculo por fórmula, debes completar los campos: Fórmula, Tipo Regla y Descripción de la Fórmula.",
          "warning"
        );
        return;
      }
    }
    if (formData.isr === "isrPersonalizado") {
      if (
        !formData.isrPersonalizadoFormula ||
        !formData.tipoReglaIsrPersonalizado ||
        !formData.isrPersonalizadoFormulaDescription
      ) {
        Swal.fire(
          "Campos Incompletos",
          "Para el ISR Personalizado, debes completar los campos: Fórmula ISR, Tipo Regla ISR y Descripción de la Fórmula ISR.",
          "warning"
        );
        return;
      }
    }
    setIsLoading(true);

    let reglaIdParaConcepto = formData.idRegla;
    let reglaIdParaIsrPersonalizado = formData.idReglaIsrPersonalizado;

    const handleError = (action, err) => {
      console.error(`Error al ${action} la regla:`, err);
      Swal.fire(
        `Error al ${action} la regla`,
        `No se pudo guardar la regla asociada.`,
        "error"
      );
      setIsLoading(false);
    };

    const formulaEsRelevante =
      formData.tipoCalculo === "formula" && formData.tipo !== "TABULAR";
    if (formulaEsRelevante) {
      const payloadRegla = {
        codigoConcepto: formData.codigoEstatal,
        contenidoRegla: formData.formula,
        descripcion: formData.formulaDescription,
        tipoRegla: formData.tipoRegla,
      };
      console.log("DATOS PARA REGLA--->", payloadRegla);
      try {
        if (formData.idRegla) {
          await ReglaService.updateRegla(formData.idRegla, payloadRegla);
        } else if (formData.formula) {
          const res = await ReglaService.createRegla(payloadRegla);
          reglaIdParaConcepto = res.id;
        }
      } catch (err) {
        handleError(formulaEsRelevante ? "actualizar" : "crear", err);
        return;
      }
    }

    if (formData.isr === "isrPersonalizado") {
      const payloadReglaIsr = {
        codigoConcepto: formData.codigoEstatal,
        contenidoRegla: formData.isrPersonalizadoFormula,
        descripcion: formData.isrPersonalizadoFormulaDescription,
        tipoRegla: formData.tipoReglaIsrPersonalizado,
      };
      console.log(
        "DATOS PARA CREACION DE REGLA DE FORMULA ISR--->",
        payloadReglaIsr
      );
      try {
        if (formData.idReglaIsrPersonalizado) {
          await ReglaService.updateRegla(
            formData.idReglaIsrPersonalizado,
            payloadReglaIsr
          );
        } else if (formData.isrPersonalizadoFormula) {
          const res = await ReglaService.createRegla(payloadReglaIsr);
          reglaIdParaIsrPersonalizado = res.id;
        }
      } catch (err) {
        handleError(
          formData.idReglaIsrPersonalizado ? "actualizar" : "crear",
          err
        );
        return;
      }
    }

    const payload = {
      id: formData.id || null,
      codigoEstatal: formData.codigoEstatal,
      codigoFederal: formData.codigoFederal,
      descripcion: formData.descripcion,
      tipo: formData.tipo,
      periodicidad: "QUINCENAL",
      tipoCalculo: formData.tipoCalculo,
      montoOficio:
        formData.tipoCalculo === "oficio" ? formData.montoOficio : null,
      visibleRecibo: formData.visibleRecibo,
      descuentoTerceros: formData.descuentoTerceros,
      formulaDescription:
        formData.tipo === "TABULAR" ? null : formData.formulaDescription,
      ordenEjecucion:
        formData.tipo === "TABULAR"
          ? null
          : formData.ordenEjecucion
          ? parseInt(formData.ordenEjecucion, 10)
          : null,
      idRegla: formData.tipo === "TABULAR" ? null : reglaIdParaConcepto,
      tipoConcepto: formData.tipoConcepto,
      esPiramidal: formData.esPiramidal === "true",
      isrGravable: formData.isr === "gravable",
      isrExento: formData.isr === "exento",
      isrParcial: !["gravable", "exento", "isrPersonalizado"].includes(
        formData.isr
      ),
      isrPersonalizado: formData.isr === "isrPersonalizado",
      valorParcialIsr: formData.isr === "parcial" ? formData.isrValue : null,
      idReglaIsrPersonalizado: reglaIdParaIsrPersonalizado,
      sdiIntegra: formData.sdi === "integra",
      sdi_no_integra: formData.sdi === "noIntegra",
      sdiParcial: !["integra", "noIntegra"].includes(formData.sdi),
      valorParcialSdi: formData.sdi === "parcial" ? formData.sdiValue : null,
      tipoTablaIsr: formData.tipoTablaIsr || null,
      tipoTabulador: formData.tipoTabulador || null,
      isstezac: formData.isstezac,
      valorReferenciaEconomica: formData.valorReferenciaEconomica,
      esAgrupado: formData.esAgrupado === "Si",
    };
    console.log("DATOS ENVIADOS AL BACK--->", payload);

    try {
      if (id) {
        await ConceptosService.updateConcepto(id, payload);
        Swal.fire("Éxito", "Concepto actualizado exitosamente", "success");
      } else {
        await ConceptosService.createConcepto(payload);
        Swal.fire("Éxito", "Concepto guardado exitosamente", "success");
      }
      navigate("/nomina/configuracion-de-nomina/conceptos");
    } catch (err) {
      console.error(err);
      Swal.fire(
        "Error",
        `No se pudo ${id ? "actualizar" : "guardar"} el concepto.`,
        "error"
      );
    } finally {
      setIsLoading(false);
    }
  };

  const handleOpenEditor = (key, title) => {
    setEditorModal({ show: true, editorKey: key, title: title });
  };

  const handleCloseEditor = () => {
    setEditorModal({ show: false, editorKey: null, title: "" });
  };

  const handleModalCodeChange = (value) => {
    if (editorModal.editorKey) {
      setFormData((prev) => ({ ...prev, [editorModal.editorKey]: value }));
    }
  };

  useEffect(() => {
    if (id) {
      fetchConcepto();
    }
  }, [id]);

  return (
    <Card title="Formulario de Conceptos">
      <div className="d-flex row">
        <FormField
          required
          label="Codigo Estatal"
          name="codigoEstatal"
          classContent="col-6"
          value={formData.codigoEstatal}
          onChange={handleChange}
        />
        <FormField
          label="Codigo Federal"
          name="codigoFederal"
          classContent="col-6"
          value={formData.codigoFederal}
          onChange={handleChange}
        />
        <FormField
          label="Descripcion"
          name="descripcion"
          type="textarea"
          classContent="col-12"
          value={formData.descripcion}
          onChange={handleChange}
        />
      </div>

      <div className="d-flex row mt-3">
        <div className="col-4 col text-center d-flex">
          <ButtonSelector
            allowDeselect={false}
            name="tipoConcepto"
            options={[
              { label: "Percepción", value: "P" },
              { label: "Deducción", value: "D" },
            ]}
            value={formData.tipoConcepto}
            onChange={(val) =>
              handleChange({ target: { name: "tipoConcepto", value: val } })
            }
          />
        </div>
      </div>

      <div className="d-flex row">
        <FormField
          label="Tipo"
          name="tipo"
          type="select"
          value={formData.tipo}
          options={[
            { label: "TABULAR", value: "TABULAR" },
            { label: "CASOS", value: "CASOS" },
            { label: "CRITERIOS", value: "CRITERIOS" },
          ]}
          classContent="col-6"
          onChange={handleChange}
        />
      </div>

      <div className="d-flex row mt-3 border-top">
        {((formData.tipoConcepto === "D" && formData.tipo !== "TABULAR") ||
          (formData.tipoConcepto === "P" && formData.tipo !== "TABULAR")) && (
          <>
            <div className="d-flex row mt-3 align-items-center">
              <div className="col text-center d-flex">
                <ButtonSelector
                  allowDeselect={false}
                  name="tipoCalculo"
                  options={[
                    { label: "Fórmula", value: "formula" },
                    { label: "Monto asignado por oficio", value: "oficio" },
                  ]}
                  value={formData.tipoCalculo}
                  onChange={(val) =>
                    handleChange({
                      target: { name: "tipoCalculo", value: val },
                    })
                  }
                />
              </div>
              <div className="col-auto"></div>
            </div>

            {formData.tipoCalculo === "formula" && (
              <div className="row g-3 mb-3  pt-3 mt-3">
                <div className="col-md-9">
                  <div className="d-flex justify-content-between align-items-center mb-2">
                    <div className="d-flex align-items-center gap-2">
                      <label className="form-label fw-bold mb-0">
                        Fórmula del Concepto
                      </label>
                      {/* Botón que abre Offcanvas (derecha) */}
                      <Button
                        variant="outline-secondary"
                        size="sm"
                        onClick={() => setShowHelp(true)}
                        title="Ayuda SpEL"
                        className="d-inline-flex align-items-center justify-content-center p-0 rounded-circle"
                        style={{ width: 28, height: 28, lineHeight: 1 }}
                      >
                        <TiDocumentText
                          size={18}
                          style={{ display: "block" }}
                        />
                      </Button>
                    </div>
                  </div>
                  <div
                    className="editor-trigger"
                    onClick={() =>
                      handleOpenEditor("formula", "Fórmula del Concepto")
                    }
                  >
                    <CodeEditor
                      value={formData.formula}
                      height="40vh"
                      readOnly={true}
                    />
                  </div>
                </div>
                <div className="col-md-3 d-flex flex-column gap-3">
                  <FormField
                    label="Orden Ejecución"
                    name="ordenEjecucion"
                    type="number"
                    placeholder="Orden de ejecución"
                    value={formData.ordenEjecucion}
                    onChange={handleChange}
                  />
                  <FormField
                    label="Tipo Regla"
                    name="tipoRegla"
                    type="select"
                    options={[
                      { label: "SPEL", value: "SPEL" },
                      { label: "DROOLS", value: "DROOLS" },
                    ]}
                    value={formData.tipoRegla}
                    onChange={handleChange}
                  />
                  <FormField
                    label="Descripción Fórmula"
                    name="formulaDescription"
                    type="textarea"
                    value={formData.formulaDescription}
                    onChange={handleChange}
                  />
                </div>
              </div>
            )}

            {formData.tipoCalculo === "oficio" && (
              <FormField
                label="Monto por oficio"
                name="montoOficio"
                classContent="col-12"
                value={formData.montoOficio}
                onChange={handleChange}
              />
            )}
          </>
        )}
        <hr className="mt-4" />

        <FormField
          label="ISR"
          name="isr"
          type="radio"
          options={[
            { label: "Gravable ISR", value: "gravable" },
            { label: "Parcialmente Gravable", value: "parcial" },
            { label: "Exento de ISR", value: "exento" },
            { label: "ISR Personalizado", value: "isrPersonalizado" },
          ]}
          value={formData.isr}
          onChange={handleChange}
        />

        {formData.isr === "parcial" && (
          <>
            <FormField
              label="Especifique ISR"
              name="isrValue"
              classContent="col-2"
              value={formData.isrValue}
              placeholder="Especifique"
              style={{ width: "100px" }}
              onChange={handleChange}
            />
            <FormField
              label="Valor de Referencia"
              name="valorReferenciaEconomica"
              type="select"
              options={[
                { label: "UMA", value: "UMA" },
                { label: "SALARIO MINIMO", value: "SALARIO MINIMO" },
              ]}
              classContent="col-2"
              style={{ width: "100px" }}
              value={formData.valorReferenciaEconomica}
              onChange={handleChange}
            />
          </>
        )}

        {(formData.isr === "gravable" || formData.isr === "empty") && (
          <FormField
            label="Tipo Tabla ISR"
            name="tipoTablaIsr"
            classContent="col-6"
            type="select"
            options={[
              { label: "QUINCENAL", value: 1 },
              { label: "MENSUAL", value: 2 },
              { label: "ANUAL", value: 3 },
            ]}
            value={formData.tipoTablaIsr}
            onChange={handleChange}
          />
        )}

        {(formData.isr === "gravable" ||
          formData.isr === "isrPersonalizado") && (
          <FormField
            label="Agrupar para cálculo de ISR"
            name="esAgrupado"
            type="radio"
            options={[
              { label: "Sí", value: "Si" },
              { label: "No", value: "No" },
            ]}
            value={formData.esAgrupado}
            onChange={handleChange}
          />
        )}

        {formData.isr === "isrPersonalizado" && (
          <div className="row g-3 mb-3 border-top pt-3 mt-3">
            <div className="col-md-7">
              <div
                className="editor-trigger"
                onClick={() =>
                  handleOpenEditor(
                    "isrPersonalizadoFormula",
                    "Fórmula para ISR Personalizado"
                  )
                }
              >
                <label className="form-label fw-bold mb-2">
                  Fórmula para ISR Personalizado
                </label>
                <CodeEditor
                  value={formData.isrPersonalizadoFormula}
                  height="40vh"
                  readOnly={true}
                />

                <small className="form-text text-muted d-block mt-1">
                  Haz clic aquí para editar en pantalla completa.
                </small>
              </div>
            </div>

            <div className="col-md-5">
              <FormField
                label="Tipo Regla ISR"
                name="tipoReglaIsrPersonalizado"
                type="select"
                options={[
                  { label: "SPEL", value: "SPEL" },
                  { label: "DROOLS", value: "DROOLS" },
                ]}
                value={formData.tipoReglaIsrPersonalizado}
                onChange={handleChange}
              />
              <FormField
                label="Descripción Fórmula ISR"
                name="isrPersonalizadoFormulaDescription"
                type="textarea"
                value={formData.isrPersonalizadoFormulaDescription}
                onChange={handleChange}
              />
            </div>
          </div>
        )}

        <hr className="mt-4" />
        <FormField
          label="Piramidar"
          name="esPiramidal"
          type="radio"
          options={[
            { label: "Piramidar", value: "true" },
            { label: "No Piramidar", value: "false" },
          ]}
          value={formData.esPiramidal}
          onChange={handleChange}
        />

        {formData.tipo === "TABULAR" && (
          <FormField
            label="Tipo Tabulador"
            name="tipoTabulador"
            classContent="col-6"
            type="select"
            options={[
              { label: "CON PLAN", value: 1 },
              { label: "SIN PLAN", value: 2 },
            ]}
            value={formData.tipoTabulador}
            onChange={handleChange}
          />
        )}

        <hr className="mt-4" />
        <FormField
          label="ISSSTEZAC"
          name="isstezac"
          classContent="col-6"
          type="checkbox"
          value={formData.isstezac}
          onChange={handleChange}
        />
        <FormField
          label="Recibo Visible"
          name="visibleRecibo"
          type="checkbox"
          value={formData.visibleRecibo}
          onChange={handleChange}
        />
        <FormField
          label="Descuento de Tercero"
          name="descuentoTerceros"
          type="checkbox"
          value={formData.descuentoTerceros}
          onChange={handleChange}
        />
      </div>
      <div className="d-flex justify-content-end mt-3">
        {can("Alta Concepto") && (
          <button className="btn me-3" onClick={handleSubmit}>
            {id ? "Actualizar" : "Guardar"}
          </button>
        )}
        <button
          className="btn"
          onClick={() => navigate("/nomina/configuracion-de-nomina/conceptos")}
        >
          Cancelar
        </button>
      </div>

      {/* Offcanvas de ayuda (derecha) */}
      <Offcanvas
        placement="end"
        show={showHelp}
        onHide={() => setShowHelp(false)}
        scroll
        backdrop
      >
        <Offcanvas.Header closeButton>
          <Offcanvas.Title>Referencia SpEL para Nómina</Offcanvas.Title>
        </Offcanvas.Header>
        <Offcanvas.Body>
          <div style={{ maxHeight: "85vh", overflowY: "auto" }}>
            <pre style={{ whiteSpace: "pre-wrap", margin: 0 }}>
              {SPEL_DOC_MD}
            </pre>
          </div>
        </Offcanvas.Body>
      </Offcanvas>

      <EditorFormulaModal
        show={editorModal.show}
        title={editorModal.title}
        code={editorModal.editorKey ? formData[editorModal.editorKey] : ""}
        onClose={handleCloseEditor}
        onCodeChange={handleModalCodeChange}
      />
    </Card>
  );
};

export default FormularioConceptos;
