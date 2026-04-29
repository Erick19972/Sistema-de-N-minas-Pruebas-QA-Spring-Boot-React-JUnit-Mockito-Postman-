import React, { useEffect, useRef, useState } from "react";
import Card from "../../../utilities/card/Card";
import CustomForm from "../../../utilities/form/CustomForm";
import { Tabs } from "antd";
import FormatoUnicoPersonal from "../../../utilities/pdf-templates/FormatoUnicoPersonal";
import ShadowComponent from "../../../utilities/pdf-templates/ShadowComponent";
import Swal from "sweetalert2";
import useGetRequest from "../../../../hooks/useGetRequest";
import ReactToPrint from "react-to-print";
import usePostRequest from "../../../../hooks/usePostRequest";

const FormatoUnicoDePersonalEstatal = () => {
  //------------------------ Estados --------------------------------------
  const [activeTab, setActiveTab] = useState("1");
  const [formData, setFormData] = useState({});
  const [enabledTabs, setEnabledTabs] = useState(["1"]);
  const [rfc, setRfc] = useState("");
  const [claveFederal, setClaveFederal] = useState("");
  const [sustituidoRfc, setSustituidoRfc] = useState("");
  const [sustituidoRfcData, setSustituidoRfcData] = useState({});
  const [mostrarFormulario, setMostrarFormulario] = useState(false);
  const [searchPerformed, setSearchPerformed] = useState(false);
  const [currentInfo, setCurrentInfo] = useState({});
  const [
    mostrarHojaDeFormatoUnicoPersonal,
    setMostrarHojaDeFormatoUnicoPersonal,
  ] = useState(false);
  const componentRef = useRef();
  const [tipoMovimientoCatalog, setTipoMovimientoCatalog] = useState([]);
  const [tipoMovimientoCatalog2, setTipoMovimientoCatalog2] = useState([]);
  const [motivoMovimientoCatalog, setMotivoMovimientoCatalog] = useState([]);
  const [tiposWithMotivoCatalog, setTiposWithMotivoCatalog] = useState([]);
  const [categoriaCatalogo, setCategoriaCatalogo] = useState([]);
  const [enableCategoriaInput, setEnableCategoriaInput] = useState(true);
  const [puesto, setPuesto] = useState("");
  const infoMovimientosDefaultvale = {
    movimientoCodigoPlaza: "7",
    subi: "12",
  };

  //------------------------ Formateo de fechas --------------------------------------
  const today = new Date();
  const day = String(today.getDate()).padStart(2, "0");
  const month = String(today.getMonth() + 1).padStart(2, "0");
  const year = today.getFullYear();
  const formattedDate = `${year}-${month}-${day}`;

  // ------------- Hooks para las peticiones --------------
  const {
    getData: obtenerPersona,
    loading,
    error,
    response: responsePersonaObtenida,
  } = useGetRequest();

  const {
    getData: obtenerTipoMovimiento,
    loading: loadingTipoMovimiento,
    error: errorTipoMovimiento,
    response: responseTipoMovimiento,
  } = useGetRequest();

  const {
    getData: obtenerTipoMotivoMovimiento,
    loading: loadingMotivoMovimiento,
    error: errorMotivoMovimiento,
    response: responseTipoMovimiento2,
  } = useGetRequest();

  const {
    postData: saveFUP,
    response: responseSaveFUP,
    loading: loadingSaveFUP,
    error: errorSaveFUP,
  } = usePostRequest();

  const {
    getData: obtenerInfoClaveFederal,
    loading: loadingInfoClaveFederal,
    error: errorInfoClaveFederal,
    response: responseInfoClaveFederal,
  } = useGetRequest();

  const {
    getData: obtenerSustituidoRfc,
    loading: loadingSustituidoRfc,
    error: errorSustituidoRfc,
    response: responseSustituidoRfc,
  } = useGetRequest();

  //------------------------ Catalogos --------------------------------------
  const [codigoPlazaCatalog, setCodigoPlazaCatalog] = useState([
    { value: "1", label: "1" },
    { value: "3", label: "3" },
    { value: "7", label: "7" },
    { value: "6", label: "6" },
    { value: "12", label: "12" },
  ]);

  const [unidadCatalog, setUnidadCatalog] = useState([
    { value: "54", label: "54" },
    { value: "99", label: "99" },
  ]);

  //------------------------ Configuración de los campos --------------------------------------
  //------------------------ Campos del empleado --------------------------------------
  const camposInformacionEmpleado = [
    { type: "divider", label: "Información del empleado" },
    {
      name: "nombre",
      label: "Nombre(s)",
      type: "text",
      placeholder: "Ingresa el (los) nombre(s)",
    },
    {
      name: "PrimerApellido",
      label: "Primer Apellido",
      type: "text",
      placeholder: "Ingresa el primer apellido",
    },
    {
      name: "SegundoApellido",
      label: "Segundo Apellido",
      type: "text",
      placeholder: "Ingresa el segundo apellido",
    },
    {
      name: "numeroEmpleado",
      label: "Número de empleado",
      type: "number",
      placeholder: "Ingresa el número de empleado",
      disabled: true,
    },
    {
      name: "region",
      label: "Región",
      type: "text",
      placeholder: "Selecciona una región",
      required: true,
    },
    {
      name: "tipoNomina",
      label: "Tipo de nómina",
      type: "text",
      placeholder: "Selecciona el tipo de nómina",
      required: true,
    },
    {
      name: "numeroSeguroSocial",
      label: "Seguro social",
      type: "number",
      placeholder: "Ingresa el número de seguro social",
      disabled: true,
    },
    {
      name: "centroDeTrabajo",
      label: "Centro de trabajo",
      type: "text",
      placeholder: "Selecciona el centro de trabajo",
      disabled: true,
    },
    {
      name: "curp",
      label: "CURP",
      type: "curp",
      placeholder: "Ingresa el curp",
      disabled: true,
    },
    {
      name: "sexo",
      label: "Sexo",
      type: "text",
      placeholder: "Selecciona un género",
      disabled: true,
    },
    {
      name: "antiguedad",
      label: "Antigüedad",
      type: "Date",
      disabled: true,
    },
    {
      name: "nivelMaximoPreparacion",
      label: "Nivel máximo de preparación",
      type: "text",
      placeholder: "Selecciona un nivel de estudios",
      disabled: true,
    },
    {
      name: "asignacionPerciboReduccionConcepto",
      label: "Concepto",
      type: "text",
      placeholder: "Ingresa el concepto",
    },
    {
      name: "asignacionPerciboReduccionImporte",
      label: "Importe",
      type: "number",
      placeholder: "Ingresa el importe",
    },
    { type: "divider", label: "Compensaciones y prestaciones" },
    {
      name: "compensacionPartida",
      label: "Partida",
      type: "text",
      placeholder: "Ingresa la partida",
    },
    {
      name: "compensacionTotal",
      label: "Total",
      type: "number",
      placeholder: "-",
    },
    {
      name: "compensacionImpuesto",
      label: "Impuesto",
      type: "number",
      placeholder: "-",
    },
    {
      name: "compensacionTotalAPagar",
      label: "Total a pagar",
      type: "number",
      placeholder: "-",
      disabled: true,
    },
    {
      name: "compensacionDesde",
      label: "Desde",
      type: "text",
    },
    {
      name: "compensacionHasta",
      label: "Hasta",
      type: "text",
    },
    {
      name: "observaciones",
      label: "Observaciones",
      type: "textarea",
      placeholder: "Ingresa las observaciones",
    },
    {
      name: "documentacionAnexa",
      label: "Documentación anexa",
      type: "file",
    },
  ];

  //------------------------ Campos de los movimientos --------------------------------------
  const camposMovimientos = [
    { type: "divider", label: "Movimientos" },
    {
      name: "movimientoPuesto",
      label: "Puesto",
      type: "text",
      placeholder: "Ingresa el puesto",
      disabled: true,
      value: puesto,
    },
    {
      name: "cat",
      label: "Categoría",
      type: "select",
      options: categoriaCatalogo,
      placeholder: "Selecciona una categoría",
      required: true,
      disabled: enableCategoriaInput,
    },
    {
      name: "movimientoTipoMovimiento",
      label: "Tipo de movimiento",
      type: "select",
      options: tipoMovimientoCatalog,
      placeholder: "Selecciona el tipo de movimiento",
      required: true,
    },
    {
      name: "movimientoDesde",
      label: "Desde",
      type: "text",
      required: true,
    },
    {
      name: "movimientoHasta",
      label: "Hasta",
      type: "hasta",
      required: true,
    },
    {
      name: "movimientoTipoMovimiento2",
      label: "Tipo de movimiento",
      type: "select",
      options: tipoMovimientoCatalog2,
      placeholder: "Selecciona el tipo de movimiento",
      required: true,
    },
    {
      name: "movimientoMotivoMovimiento",
      label: "Motivo de movimiento",
      type: "select",
      options: motivoMovimientoCatalog,
      placeholder: "Selecciona un motivo del movimiento",
      required: true,
    },
    {
      name: "movimientoCodigoPlaza",
      label: "Código de plaza",
      type: "text",
      placeholder: "Ingresa el código de plaza",
      required: true,
    },
    {
      name: "unidad",
      label: "Unidad",
      type: "select",
      options: unidadCatalog,
      placeholder: "Selecciona una unidad",
      required: true,
    },
    {
      name: "subi",
      label: "Subi",
      type: "text",
      placeholder: "Ingresa el subi",
      required: true,
    },
    {
      name: "movimientoDesde2",
      label: "Desde",
      type: "text",
      required: true,
    },
    {
      name: "movimientoHasta2",
      label: "Hasta",
      type: "text",
      required: true,
    },
    {
      name: "descripcionPuestoOCategoria",
      label: "Descripción del puesto o categoría",
      type: "text",
      placeholder: "Ingresa la descripción del puesto o categoría",
    },
    {
      name: "nuevoCentroDeTrabajo",
      label: "Nuevo centro de trabajo",
      type: "text",
      placeholder: "Ingresa el nuevo centro de trabajo",
    },
  ];

  //------------------------ Campos de los sustituidos --------------------------------------
  const camposDeLosSustituidos = [
    { type: "divider", label: "Datos del (los) sustituido(s)" },
    {
      name: "datosRfc",
      label: "RFC",
      type: "text",
      placeholder: "Ingresa el RFC",
      required: true,
      disabled: true,
    },
    {
      name: "datosNoEemp",
      label: "Número de empleado",
      type: "text",
      placeholder: "Ingresa el número de empleado",
      disabled: true,
    },
    {
      name: "datosTipoDeNomina",
      label: "Tipo de nomina",
      type: "text",
      placeholder: "Selecciona un tipo de nomina",
      disabled: true,
    },
    {
      name: "datosCURP",
      label: "CURP",
      type: "curp",
      placeholder: "Ingresa el curp",
      disabled: true,
    },
    {
      name: "datosPrimerApellido",
      label: "Primer Apellido",
      type: "text",
      placeholder: "Ingresa el primer apellido",
      disabled: true,
    },
    {
      name: "datosSegundoApellido",
      label: "Segundo Apellido",
      type: "text",
      placeholder: "Ingresa el segundo apellido",
      disabled: true,
    },
    {
      name: "datosNombre",
      label: "Nombre(s)",
      type: "text",
      placeholder: "Ingresa el (los) nombre(s)",
      disabled: true,
    },
    {
      name: "datosMotivo",
      label: "Motivo",
      type: "text",
      placeholder: "Selecciona un motivo",
      required: true,
    },
    {
      name: "datosDesde",
      label: "Desde",
      type: "text",
      required: true,
    },
    {
      name: "datosHasta",
      label: "Hasta",
      type: "text",
      required: true,
    },
  ];

  //------------------------ Campos del recurso --------------------------------------
  const camposDelRecurso = [
    { type: "divider", label: "Datos del recurso" },
    {
      name: "recursoDesde",
      label: "Desde",
      type: "text",
      required: true,
    },
    {
      name: "recursoHasta",
      label: "Hasta",
      type: "text",
      required: true,
    },
  ];

  const handleFormChange = (data) => {
    // Actualiza el estado en tiempo real con los datos de cada campo
    if (data.compensacionImpuesto && data.compensacionTotal) {
      data.compensacionTotalAPagar =
        data.compensacionTotal - data.compensacionImpuesto;
    }
    setFormData((prevData) => ({
      ...prevData,
      ...data,
    }));
  };

  const handleNextTab = (data) => {
    // Guarda los datos del formulario actual en el estado
    setFormData((prevData) => ({
      ...prevData,
      ...data,
      rfc: currentInfo.rfc,
      fecha: formattedDate,
      movimientoClaveFederal: claveFederal,
      movimientoPuesto: puesto,
    }));
    // Avanza al siguiente tab y habilita el siguiente tab
    const nextTab = (parseInt(activeTab) + 1).toString();
    setActiveTab(nextTab);
    setEnabledTabs((prevTabs) => [...prevTabs, nextTab]);
  };

  const handleChangeRfc = (e) => {
    setRfc(e.target.value);
  };

  const handleValidarRfc = async (e) => {
    e.preventDefault();
    setMostrarFormulario(false);
    setMostrarHojaDeFormatoUnicoPersonal(false);
    setActiveTab("1");
    setEnabledTabs(["1"]);
    await obtenerPersona(
      `/recursos_humanos/api/empleadoFup/obtenerDetallesDePersonaPorRfc/${rfc}`
    );
    await obtenerTipoMovimiento(
      `/recursos_humanos/api/tipo-movimiento/obtener/lista-movimientos`
    );
    await obtenerTipoMotivoMovimiento(
      `/recursos_humanos/api/motivos-movimiento/movimientos/obtener/lista-motivos-movimiento`
    );
  };

  const handleSave = async () => {
    const tipoMov = responseTipoMovimiento.find(
      (movimiento) =>
        movimiento.idTipoMovimiento === formData.movimientoTipoMovimiento
    );
    const motivoMov = responseTipoMovimiento2.find(
      (motivo) => motivo.claveMotivo === formData.movimientoMotivoMovimiento
    );
    await setFormData((prevData) => ({
      ...prevData,
      movimientoDescCorta: tipoMov.descripcionCorta,
      tipoMotivoDesc: motivoMov.descripcionTipoMovimiento,
      documentacion: tipoMov.documentacion,
      status: 1,
    }));

    let data = formData;
    data.movimientoDescCorta = tipoMov.descripcionCorta;
    (data.tipoMotivoDesc = motivoMov.descripcionCorta),
      (data.documentacion = tipoMov.documentacion);
    data.status = 1;
    data.empleadoId = currentInfo.numeroEmpleado;

    saveFUP(`/recursos_humanos/api/formatos/fup/guardar-fup`, data);
  };

  const handleChangeClaveFederal = (e) => {
    setClaveFederal(e.target.value);
  };

  const handleValidarClaveFederal = async (e) => {
    e.preventDefault();
    await obtenerInfoClaveFederal(
      `/recursos_humanos/api/empleadoFup/obtenerPlazaPorClaveFederal/${claveFederal}`
    );
  };

  const handleChangeSustituidoRfc = (e) => {
    setSustituidoRfc(e.target.value);
  };

  const handleValidarSustituidoRfc = async (e) => {
    e.preventDefault();
    await obtenerSustituidoRfc(
      `/recursos_humanos/api/empleadoFup/obtenerDetallesDePersonaPorRfc/${sustituidoRfc}`
    );
  };

  // Función que crea los campos con valores por defecto
  const crearCampos = (fields) =>
    fields.map((field) => ({
      ...field,
      defaultValue: "",
    }));

  // Función llenar los campos con la información existente
  const editarCampos = (fields, data) =>
    fields.map((field) => ({
      ...field,
      defaultValue: data[field.name],
    }));

  // Campos para el formulario de creación
  const camposCrearInformacionEmpleado = crearCampos(camposInformacionEmpleado);
  const camposCrearMovimientos = crearCampos(camposMovimientos);
  const camposEditarMovimientos = editarCampos(
    camposMovimientos,
    infoMovimientosDefaultvale
  );
  const camposCrearDeLosSustituidos = crearCampos(camposDeLosSustituidos);
  const camposCrearDelRecurso = crearCampos(camposDelRecurso);
  const camposEditar = editarCampos(camposInformacionEmpleado, currentInfo);
  const camposCrearDeLosSustituidosE = editarCampos(
    camposDeLosSustituidos,
    sustituidoRfcData
  );

  // Vistas de las Tabs
  const items = [
    {
      key: "1",
      label: "Información del empleado",
      children: (
        <>
          <CustomForm
            fields={camposEditar}
            onSubmit={handleNextTab}
            onChange={handleFormChange}
            buttonText="Siguiente"
          />
        </>
      ),
      disabled: !enabledTabs.includes("1"),
    },
    {
      key: "2",
      label: "Movimientos",
      children: (
        <>
          <form onSubmit={handleValidarClaveFederal}>
            <div className="col-sm-12 col-md-6 mb-3 d-flex">
              <div className="d-block w-100">
                <label className="d-block">Clave federal</label>
                <input
                  type="text"
                  name="claveFederal"
                  className="w-100"
                  placeholder={"Ingresa la clave federal"}
                  onChange={handleChangeClaveFederal}
                  value={claveFederal}
                />
              </div>
              <div className="d-flex align-items-end">
                <button
                  style={{ height: "56px" }}
                  className="btn btn-custom-primary mx-3"
                >
                  Validar
                </button>
              </div>
            </div>
          </form>
          <CustomForm
            fields={camposEditarMovimientos}
            onSubmit={handleNextTab}
            onChange={handleFormChange}
            buttonText="Siguiente"
          />
        </>
      ),
      disabled: !enabledTabs.includes("2"),
    },
    {
      key: "3",
      label: "Datos del (los) sustituido(s)",
      children: (
        <>
          <form onSubmit={handleValidarSustituidoRfc}>
            <div className="col-sm-12 col-md-6 mb-3 d-flex">
              <div className="d-block w-100">
                <label className="d-block">RFC</label>
                <input
                  type="text"
                  name="rfcSustutuido"
                  className="w-100"
                  placeholder={"Ingresa el RFC"}
                  onChange={handleChangeSustituidoRfc}
                  value={sustituidoRfc}
                />
              </div>
              <div className="d-flex align-items-end">
                <button
                  style={{ height: "56px" }}
                  className="btn btn-custom-primary mx-3"
                >
                  Validar
                </button>
              </div>
            </div>
          </form>
          {sustituidoRfcData.datosRfc && (
            <CustomForm
              fields={camposCrearDeLosSustituidosE}
              onSubmit={handleNextTab}
              onChange={handleFormChange}
              buttonText="Siguiente"
            />
          )}
        </>
      ),
      disabled: !enabledTabs.includes("3"),
    },
    {
      key: "4",
      label: "Datos del recurso",
      children: (
        <CustomForm
          fields={camposCrearDelRecurso}
          onSubmit={handleSave}
          onChange={handleFormChange}
          buttonText="Guardar"
        />
      ),
      disabled: !enabledTabs.includes("4"),
    },
  ];

  useEffect(() => {
    if (responseInfoClaveFederal) {
      setPuesto(responseInfoClaveFederal[0].puesto);
      const output = responseInfoClaveFederal.map((item) => {
        return {
          value: item.cat,
          label: item.cat,
        };
      });
      if (puesto) {
        setFormData((prevData) => ({
          ...prevData,
          puesto,
        }));
      }
      setCategoriaCatalogo(output);
      setEnableCategoriaInput(false);
    } else setEnableCategoriaInput(true);
    if (responseTipoMovimiento) {
      const output = responseTipoMovimiento.map((item) => {
        return {
          value: item.idTipoMovimiento,
          label: item.idTipoMovimiento,
        };
      });
      setTipoMovimientoCatalog(output);
    }
    if (responseTipoMovimiento2) {
      const output = responseTipoMovimiento2.map((item) => {
        return {
          value: item.claveTipoMovimiento,
          label: item.claveTipoMovimiento,
        };
      });
      const unique = new Set();
      const filtered = output.filter((obj) => {
        if (!unique.has(obj.value)) {
          unique.add(obj.value);
          return true;
        }
        return false;
      });
      setTipoMovimientoCatalog2(filtered);
      setTiposWithMotivoCatalog(responseTipoMovimiento2);
    }
  }, [
    responseInfoClaveFederal,
    responseTipoMovimiento,
    responseTipoMovimiento2,
  ]);

  useEffect(() => {
    if (responsePersonaObtenida) {
      let data = responsePersonaObtenida[0];
      data.rfc = rfc;
      setCurrentInfo(data);
      setMostrarFormulario(true);
    } else if (searchPerformed) {
      alert("RFC no encontrado");
    }
    if (responseSustituidoRfc) {
      let data = responseSustituidoRfc[0];
      setSustituidoRfcData({
        datosRfc: sustituidoRfc,
        datosNoEemp: data.numeroEmpleado,
        datosTipoDeNomina: data.tipoNomina,
        datosCURP: data.curp,
        datosPrimerApellido: data.apellidoPaterno,
        datosSegundoApellido: data.apellidoMaterno,
        datosNombre: data.nombre,
      });
    }
    // else if (searchPerformed) {
    // alert("RFC no encontrado");
    // }
    setSearchPerformed(true);
  }, [responsePersonaObtenida, responseSustituidoRfc]);

  useEffect(() => {
    if (responseSaveFUP != null) {
      setFormData((prevData) => ({
        ...prevData,
        folio: responseSaveFUP.idFup,
      }));
      Swal.fire({
        title: "Se guardó la filiación correctamente",
        icon: "success",
        confirmButtonText: "Aceptar",
      });
      setMostrarHojaDeFormatoUnicoPersonal(true);
      setMostrarFormulario(false);
      setActiveTab("1");
      setEnabledTabs(["1"]);
    } else if (errorSaveFUP) {
      Swal.fire({
        title: "Hubo un error al guardar al guardar el FUP",
        icon: "error",
        confirmButtonText: "Cerrar",
      });
    }
  }, [responseSaveFUP, errorSaveFUP]);

  useEffect(() => {
    if (formData.movimientoTipoMovimiento2) {
      const filterValue = tiposWithMotivoCatalog
        .filter(
          (obj) => obj.claveTipoMovimiento == formData.movimientoTipoMovimiento2
        )
        .map((obj) => ({
          value: obj.claveMotivo,
          label: obj.claveMotivo,
        }));
      setMotivoMovimientoCatalog(filterValue);
    }
  }, [formData.movimientoMotivoMovimiento, formData.movimientoTipoMovimiento2]);

  return (
    <>
      {!mostrarHojaDeFormatoUnicoPersonal && (
        <Card title="Validar RFC">
          <form onSubmit={handleValidarRfc}>
            <div className="col-sm-12 col-md-6 mb-3 d-flex">
              <div className="d-block w-100">
                <label className="d-block">RFC</label>
                <input
                  type="text"
                  name="validarRFC"
                  className="w-100"
                  placeholder={"Ingresa el RFC"}
                  onChange={handleChangeRfc}
                  value={rfc}
                />
              </div>
              <div className="d-flex align-items-end">
                <button
                  style={{ height: "56px" }}
                  className="btn btn-custom-primary mx-3"
                >
                  Validar
                </button>
              </div>
            </div>
          </form>
        </Card>
      )}
      {mostrarFormulario && (
        <Card title="Formato único de personal estatal">
          <Tabs activeKey={activeTab} onChange={setActiveTab} items={items} />
        </Card>
      )}
      {mostrarHojaDeFormatoUnicoPersonal && (
        <Card title="Formato único de personal estatal">
          <div className="center-card">
            <link rel="stylesheet" href="/css/FormatoUnicoPersonal.css" />
            <div>
              <ReactToPrint
                trigger={() => (
                  <button className="btn btn-custom-primary m-3">
                    Descargar
                  </button>
                )}
                content={() => componentRef.current}
              />
              <ShadowComponent>
                <FormatoUnicoPersonal data={formData} ref={componentRef} />
              </ShadowComponent>
            </div>
          </div>
        </Card>
      )}
    </>
  );
};

export default FormatoUnicoDePersonalEstatal;
