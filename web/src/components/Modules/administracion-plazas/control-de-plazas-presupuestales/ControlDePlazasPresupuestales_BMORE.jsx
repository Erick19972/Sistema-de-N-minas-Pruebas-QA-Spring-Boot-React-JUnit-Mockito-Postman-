import React, { useState } from "react";
import Card from "../../../utilities/card/Card";
import Table from "../../../utilities/table/Table";
import CustomModal from "../../../utilities/modal/CustomModal";
import { Dropdown, Select, Space } from "antd";
import { CgMoreVertical } from "react-icons/cg";
import { IconButton } from "@mui/material";
import CustomForm from "../../../utilities/form/CustomForm";
import { MdDeleteOutline } from "react-icons/md";
import "./controlDePlazasPresupuestales.css";
import Swal from "sweetalert2";
import { FortmatoDeDinero } from "../../../../functions/FortmatoDeDinero";

export default function ControlDePlazasPresupuestales_BMORE () {
  const [centroDeTrabajoId, setCentroDeTrabajoId] = useState(null);
  const [estatusId, setEstatusId] = useState(null);
  const [centrosDeTrabajo, setCentrosDeTrabajo] = useState([]);
  const [partesDividir, setPartesDividir] = useState([]);
  const [estatus, setEstatus] = useState([]);
  const [typeRender, setTypeRender] = useState(0);
  const initialRow = [{ id: Date.now(), hours: "", budget: "" }];
  const [rows, setRows] = useState(initialRow);

  const parseCurrency = (value) => {
    if (typeof value !== "string") {
      console.warn("Valor inesperado en parseCurrency:", value); // Opcional, para depurar.
      value = "";
    }
    return parseFloat(value.replace(/[^\d.-]/g, "")) || 0; // Convierte "$ 7,500.00" a 7500
  };

  const handleAddRow = () => {
    setRows([...rows, { id: Date.now(), hours: "", budget: "" }]);
  };

  const handleDeleteRow = (id) => {
    setRows(rows.filter((row) => row.id !== id));
  };

  const handleInputChange = (id, field, value) => {
    setRows(
      rows.map((row) => (row.id === id ? { ...row, [field]: value } : row))
    );
  };

  // Estado para controlar la visibilidad del modal de eliminación
  const [openModalEliminar, setOpenModalEliminar] = useState(false);

  // Estado para controlar la visibilidad del modal de dividir
  const [openModalDividir, setOpenModalDividir] = useState(false);

  // Estado para manejar la información actual de una plaza en edición/eliminación
  const [currentInfo, setCurrentInfo] = useState(false);

  const [openModal, setOpenModal] = useState(false);

  const handleBuscar = () => {};

  const handleDetalles = () => {
    openCloseModal();
  };

  const handleBack = () => {
    setTypeRender(0);
  };

  const showFormAgregar = () => {
    setTypeRender(1);
  };

  const formAgregar = () => {
    return showFormAgregar();
  };

  // Muestra el formulario para editar una plaza existente.
  const showFormActualizar = (info) => {
    setCurrentInfo(info);
    setTypeRender(2);
  };

  // Muestra el modal de confirmación para eliminar una plaza.
  const showModalEliminar = (info) => {
    setCurrentInfo(info);
    setOpenModalEliminar(true);
  };

  const showModalDividir = (info) => {
    setCurrentInfo(info);
    setOpenModalDividir(true);
    console.log(info);
  };

  const calculateRemainingHours = () => {
    const totalUsedHours = rows.reduce((sum, row) => {
      const hours = parseFloat(row.hours); // Convertir a número
      return sum + (isNaN(hours) ? 0 : hours); // Ignorar valores no válidos
    }, 0);
    return currentInfo.horas - totalUsedHours;
  };

  const calculateRemainingBudget = () => {
    const totalUsedBudget = rows.reduce((sum, row) => {
      const budget = parseFloat(row.budget);
      return sum + (isNaN(budget) ? 0 : budget);
    }, 0);
    const initialBudget = parseCurrency(currentInfo.estadoPresupuesto);
    return initialBudget - totalUsedBudget;
  };

  const remainingHours = calculateRemainingHours();
  const remainingBudget = calculateRemainingBudget();

  const handleConfirmDivision = () => {
    const divisionJSON = rows.map((row) => ({
      centroTrabajo: currentInfo.centroTrabajo,
      tipoPlaza: currentInfo.tipoPlaza,
      estadoPlaza: currentInfo.estadoPlaza,
      fechaAsignacion: currentInfo.fechaAsignacion,
      horas: row.hours,
      estadoPresupuesto: FortmatoDeDinero(row.budget),
    }));

    if (remainingHours < 0 || remainingBudget < 0) {
      Swal.fire({
        title: "Error",
        text: "Las horas o el presupuesto exceden el total de la plaza, revisa los valores",
        icon: "error",
        confirmButtonText: "Aceptar",
      });
      return;
    } else if (remainingHours > 0 || remainingBudget > 0) {
      Swal.fire({
        title: "Error",
        text: "Las horas o el presupuesto no han sido asignados completamente, revisa los valores",
        icon: "error",
        confirmButtonText: "Aceptar",
      });
      return;
    } else {
      Swal.fire({
        title: "Plazas divididas correctamente",
        icon: "success",
        confirmButtonText: "Aceptar",
      });
      setData((prevData) => [...prevData, ...divisionJSON]);
      setData((prevData) =>
        prevData.filter((item) => item.idPlaza !== currentInfo.idPlaza)
      );
      handleCancel();
      return divisionJSON;
    }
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

  const openCloseModal = () => setOpenModal(!openModal);

  const handleCancel = () => {
    setOpenModalEliminar(false);
    setOpenModalDividir(false);
    setRows(initialRow);
  };

  const campos = [
    {
      name: "idPlaza",
      label: "ID Plaza",
      type: "text",
      placeholder: "Ingresa el número de la plaza",
      required: true,
    },
    {
      name: "centroTrabajo",
      label: "Centro de trabajo",
      type: "text",
      placeholder: "Ingresa el centro de trabajo",
      required: true,
    },
    {
      name: "tipoPlaza",
      label: "Tipo de plaza",
      type: "text",
      placeholder: "Ingresa el tipo de plaza",
      required: true,
    },
    {
      name: "estadoPlaza",
      label: "Estado de la plaza",
      type: "text",
      placeholder: "Ingresa el estado de la plaza",
      required: true,
    },
    {
      name: "fechaAsignacion",
      label: "Fecha de asignación",
      type: "date",
      placeholder: "Ingresa la fecha de asignación",
      required: true,
    },
    {
      name: "horas",
      label: "Horas",
      type: "number",
      placeholder: "Ingresa las horas",
      required: true,
    },
    {
      name: "estadoPresupuesto",
      label: "Estado de presupuesto",
      type: "number",
      placeholder: "Ingresa el estado de presupuesto",
      required: true,
    },
  ];

  const camposCrear = crearCampos(campos);
  const camposEditar = editarCampos(campos, currentInfo);

  const [data, setData] = useState([
    {
      idPlaza: "01",
      centroTrabajo: "32DPR08510",
      tipoPlaza: "Docente",
      estadoPlaza: "Vacante",
      fechaAsignacion: "20/Nov/2024",
      horas: "25",
      estadoPresupuesto: "$ 7,500.00",
    },
    {
      idPlaza: "02",
      centroTrabajo: "32DPR0757J",
      tipoPlaza: "Docente",
      estadoPlaza: "Vacante",
      fechaAsignacion: "22/Nov/2024",
      horas: "40",
      estadoPresupuesto: "$ 7,500.00",
    },
    {
      idPlaza: "03",
      centroTrabajo: "32DPR0475B",
      tipoPlaza: "Supervisor",
      estadoPlaza: "Cancelada",
      fechaAsignacion: "25/Nov/2024",
      horas: "25",
      estadoPresupuesto: "$ 9,500.00",
    },
    {
      idPlaza: "04",
      centroTrabajo: "32DPR0487G",
      tipoPlaza: "Director",
      estadoPlaza: "Vacante",
      fechaAsignacion: "25/Nov/2024",
      horas: "10",
      estadoPresupuesto: "$ 8,500.00",
    },
    {
      idPlaza: "05",
      centroTrabajo: "32DPR1238G",
      tipoPlaza: "Docente",
      estadoPlaza: "Ocupada",
      fechaAsignacion: "15/Nov/2024",
      horas: "40",
      estadoPresupuesto: "$ 7,500.00",
    },
  ]);

  // Definición de columnas de la tabla
  const columns = [
    {
      header: "ID Plaza",
      accessorKey: "idPlaza",
      filterFn: "includesString",
    },
    {
      header: "Centro de trabajo",
      accessorKey: "centroTrabajo",
      filterFn: "includesString",
    },
    {
      header: "Tipo de Plaza",
      accessorKey: "tipoPlaza",
      filterFn: "includesString",
    },
    {
      header: "Estado de plaza",
      accessorKey: "estadoPlaza",
      filterFn: "includesString",
    },
    {
      header: "Fecha de asignación o cancelación",
      accessorKey: "fechaAsignacion",
      filterFn: "includesString",
    },
    {
      header: "Horas",
      accessorKey: "horas",
      filterFn: "includesString",
    },
    {
      header: "Estado de presupuesto",
      accessorKey: "estadoPresupuesto",
      filterFn: "includesString",
    },
    {
      id: "actions",
      header: "Acciones",
      size: 30,
      cell: ({ row }) => {
        const items = [
          {
            label: (
              <a onClick={handleDetalles}>
                <i className="bi bi-pencil" /> Detalles
              </a>
            ),
            key: "1",
          },
          {
            label: (
              <a onClick={() => showFormActualizar(row.original)}>
                <i className="bi bi-pencil" /> Editar
              </a>
            ),
            key: "2",
          },
          {
            label: (
              <a onClick={() => showModalEliminar(row.original)}>
                <i className="bi bi-trash3" /> Eliminar
              </a>
            ),
            key: "3",
          },
        ];

        return (
          <>
            <button
              className="btn btn-custom-primary mx-1"
              onClick={() => showModalDividir(row.original)}
            >
              Dividir
            </button>
            <Dropdown
              menu={{
                items,
              }}
              trigger={["click"]}
            >
              <a onClick={(e) => e.preventDefault()}>
                <Space>
                  <IconButton type="link" className="button-options">
                    <CgMoreVertical />
                  </IconButton>
                </Space>
              </a>
            </Dropdown>
          </>
        );
      },
    },
  ];

  return (
    <>
      <Card
        title={
          typeRender === 1
            ? "Agregar plaza presupuestal"
            : typeRender === 2
            ? "Editar plaza presupuestal"
            : "Control de plazas presupuestales"
        }
        back={typeRender === 1 || typeRender === 2 ? handleBack : null}
        show={typeRender === 0}
      >
        {typeRender === 0 && (
          <>
            <Table
              buttonName={"Nuevo"}
              tableDesign={"centros-trabajo"}
              data={data}
              columns={columns}
              modalNewElement={formAgregar}
              filter={
                <div>
                  <Select
                    style={{
                      width: 200,
                    }}
                    placeholder="Centro de trabajo"
                    options={centrosDeTrabajo}
                    value={centroDeTrabajoId}
                    onChange={(value) => setCentroDeTrabajoId(value)}
                    className="mx-1"
                  />
                  <Select
                    style={{
                      width: 200,
                    }}
                    placeholder="Estatus"
                    options={estatus}
                    value={estatusId}
                    onChange={(value) => setEstatusId(value)}
                    className="mx-1"
                  />
                  <button
                    className="btn btn-custom-primary"
                    onClick={handleBuscar}
                  >
                    Generar reporte
                  </button>
                </div>
              }
            />
          </>
        )}
        {typeRender === 1 && (
          <CustomForm
            // onSubmit={handleAgregar}
            fields={camposCrear}
            buttonText="Guardar"
          />
        )}
        {typeRender === 2 && (
          <CustomForm
            // onSubmit={handleActualizar}
            fields={camposEditar}
            buttonText="Guardar"
          />
        )}
      </Card>
      <CustomModal
        open={openModal}
        close={openCloseModal}
        title="Vacante: Docente suplente de español para primaria"
        width="80%"
        height="90%"
      >
        <div className="d-flex justify-content-between">
          <div style={{ width: "50%" }}>
            <p>Sostenimiento: Dirección estatal</p>
            <p>Plaza: Docente nivel primaria</p>
            <p>Fecha de inicio de ocupación: 02 de diciembre 2024</p>
            <p>Clave CT: 32DPR0851O</p>
            <p>Titular de la vacante: Ortiz Moreno Ana Lilia</p>
            <p>Servicio educativo de la vacante: Educación Primaria</p>
            <p>Recurso presupuestal: $7,500.00</p>
            <p>Vacante: Suplente de asignatura de español</p>
            <p>Horas: 25</p>
            <p>Fecha de termino de la ocupacion: 28 de febrero de 2025</p>
            <p>CURP del titular de la vacante: OIMA650115MZCLAS01</p>
            <p>Motivo de la vacante: Permiso de maternidad</p>
            <p>Lista ordenada: En revisión</p>
            <p>ID de evaluación: 012</p>
          </div>
          <div style={{ width: "50%" }}>
            <p>Requisitos:</p>
            <p>
              1. Los aspirantes deberán cumplir con los siguientes requisitos
              para participar en el proceso de selección:
            </p>
            <p>1.1 Acreditar estudios mínimos de licenciatura</p>
            <p>
              1.2 Contar con formación docente pedagógica o cubir el perfil afín
              al área de conocimiento del nivel, servicio o materia educativa a
              que aspira
            </p>
            <p>
              1.3 No ocupar plaza docente, técnico docente o de Dirección con
              nombramiento definitivo en el mismo nivel educativo en que desea
              participar. En caso de participar en un nivel educativo distinto y
              sea sujeto de asignación de plaza, se deberá apegar a lo dispuesto
              en las reglas en materia de compatibilidad de plazas, emitidas por
              la Unidad del Sistema para la Carrera de las Mestras y los
              Maestros
            </p>
            <p>{`1.4 No estar inhabilitado(a) para el servicio público ni tener otro impedimento legal`}</p>
          </div>
        </div>
      </CustomModal>
      <CustomModal
        open={openModalEliminar}
        close={handleCancel}
        title={"Eliminar plaza presupuestal"}
        messageButtonOk={"Eliminar"}
      >
        <p>¿Estás seguro que quieres eliminar la plaza?</p>
      </CustomModal>
      <CustomModal
        open={openModalDividir}
        close={handleCancel}
        title={"Dividir plaza presupuestal"}
        messageButtonOk={"Dividir"}
        width="50%"
        height="90%"
        ok={handleConfirmDivision}
      >
        <hr />
        <div className="d-flex justify-content-between">
          <div className="w-50">
            <h5>Información de la plaza</h5>
            <div>Horas: {currentInfo.horas}</div>
            <div>Presupuesto: {currentInfo.estadoPresupuesto}</div>
          </div>
          <div className="w-50">
            <h5>Dividir presupuesto</h5>
            <div>
              Horas restantes: {remainingHours >= 0 ? remainingHours : 0}
            </div>
            <div>
              Presupuesto restante: 
              {remainingBudget >= 0 ? FortmatoDeDinero(remainingBudget) : 0}
            </div>
          </div>
        </div>
        <hr />
        {rows.map((row) => (
          <div key={row.id} className="my-2 w-100">
            <input
              type="number"
              placeholder="Horas"
              value={row.hours}
              onChange={(e) =>
                handleInputChange(row.id, "hours", e.target.value)
              }
              className="with-custom"
              required
            />
            <input
              type="number"
              placeholder="Presupuesto"
              className="with-custom mx-2"
              value={row.budget}
              onChange={(e) =>
                handleInputChange(row.id, "budget", e.target.value)
              }
              required
            />
            <IconButton type="link" onClick={() => handleDeleteRow(row.id)}>
              <MdDeleteOutline />
            </IconButton>
          </div>
        ))}
        <button
          className="btn btn-custom-addrow text-start w-100"
          onClick={handleAddRow}
        >
          + Nueva fila
        </button>
      </CustomModal>
    </>
  );
};
