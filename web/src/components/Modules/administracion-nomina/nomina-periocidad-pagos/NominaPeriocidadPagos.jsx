import { useEffect, useState } from "react";
import Card from "../../../utilities/card/Card";
import Table from "../../../utilities/table/Table";
import CustomForm from "../../../utilities/form/CustomForm";
import CustomModal from "../../../utilities/modal/CustomModal";
import useGetRequest from "../../../../hooks/useGetRequest";
import usePostRequest from "../../../../hooks/usePostRequest";
import "./nominaPeriocidadPagos.css";
import { Dropdown, Space, Button } from "antd";
import { CgMoreVertical } from "react-icons/cg";
import Swal from "sweetalert2";

const NominaPeriocidadPagos = () => {
  const [nominaPeriocidadPagos, setNominaPeriocidadPagos] = useState([]);
  const [isEdit, setIsEdit] = useState(false);

  // Estado para controlar la visibilidad del modal de eliminación
  const [openModalEliminar, setOpenModalEliminar] = useState(false);

  // Estado para manejar la información actual de una periocidad de pago en edición/eliminación
  const [currentInfo, setCurrentInfo] = useState(false);

  // Estado para manejar el tipo de renderización (0 = tabla, 1 = agregar, 2 = editar)
  const [typeRender, setTypeRender] = useState(0);

  // Custom hooks
  const {
    getData: obtenerNominaPeriocidadPagos,
    response: responseNominaPeriocidadPagos,
  } = useGetRequest();

  const {
    postData: agregarNominaPeriocidadPago,
    response: responseNominaPeriocidadPago,
    loading: loadingNominaPeriocidadPago,
    error: errorNominaPeriocidadPago,
  } = usePostRequest();

  const {
    postData: eliminarNominaPeriocidadPago,
    response: responseNominaPeriocidadPagoEliminado,
    loading: loadingNominaPeriocidadPagoEliminado,
    error: errorNominaPeriocidadPagoEliminado,
  } = usePostRequest();

  const estatusPeriocidadPago = [
    { label: "Activo", value: 1 },
    { label: "Inactivo", value: 2 },
  ];

  // Muestra el formulario para agregar un nueva periocidad de pago.
  const showFormAgregar = () => {
    setTypeRender(1);
  };

  const formAgregar = () => {
    return showFormAgregar();
  };

  // Muestra el formulario para editar una periocidad de pago
  const showFormActualizar = (info) => {
    console.log(info);
    setCurrentInfo(info);
    setTypeRender(2);
  };

  // Muestra el modal de confirmación para eliminar una periocidad de pago
  const showModalEliminar = (info) => {
    setCurrentInfo(info);
    setOpenModalEliminar(true);
  };

  // Envía los datos del formulario para agregar una nueva periocidad de pago
  const handleAgregar = async (nominaPeriocidadPago) => {
    agregarNominaPeriocidadPago(
      `/recursos_humanos/nomina-perocidad-pago/guardar-nomina-perocidad-pago`,
      nominaPeriocidadPago
    );
  };

  const handleActualizar = async (tipoNomina) => {
    // Envía los datos al servidor
    agregarNominaPeriocidadPago(
      `/recursos_humanos/nomina-perocidad-pago/actualizar-nomina-perocidad-pago`,
      tipoNomina
    );
  };

  // Envía el id nomina para eliminarlo
  const handleEliminar = () => {
    eliminarNominaPeriocidadPago(
      `/recursos_humanos/nomina-perocidad-pago/eliminar/eliminar-nomina-perocidad-pago/${currentInfo.id}`
    );
  };

  // Metodo para cancelar la eliminacion de periocidad de pagos
  const handleCancel = () => {
    setOpenModalEliminar(false);
  };

  const handleBack = () => {
    setTypeRender(0);
  };

  // Creacion de columnas para la tabla
  const columns = [
    {
      header: "Clave",
      accessorKey: "clave",
      filterFn: "includesString",
    },
    {
      header: "Descripcion",
      accessorKey: "descripcion",
      filterFn: "includesString",
    },
    {
      header: "Fecha Inicio Vigencia",
      accessorKey: "fechaInicio",
      filterFn: "includesString",
    },
    {
      header: "Fecha Final Vigencia",
      accessorKey: "fechaFin",
      filterFn: "includesString",
    },
    {
      header: "Estatus",
      accessorKey: "estatus",
      filterFn: "includesString",
      cell: ({ row }) => (row.original.estatus === 1 ? "Activo" : "Inactivo"),
    },
    {
      id: "actions",
      header: "Acciones",
      size: 30,
      cell: ({ row }) => {
        const items = [
          {
            key: "1",
            label: (
              <div onClick={() => showFormActualizar(row.original)}>
                <i className="bi bi-pencil" /> Editar
              </div>
            ),
          },
          {
            key: "2",
            label: (
              <div onClick={() => showModalEliminar(row.original)}>
                <i className="bi bi-trash3" /> Eliminar
              </div>
            ),
          },
        ];

        return (
          <Dropdown menu={{ items }} trigger={["click"]}>
            <Button type="text" className="button-options">
              <Space>
                <CgMoreVertical />
              </Space>
            </Button>
          </Dropdown>
        );
      },
    },
  ];

  // Campos del formulario
  const campos = [
    {
      name: "clave",
      label: "Clave",
      type: "text",
      placeholder: "Ingresa clave de periocidad de pago",
      required: true,
    },
    {
      name: "descripcion",
      label: "Descripción periodidad de pago",
      type: "text",
      placeholder: "Ingresa descripción periocidad de pago",
      required: true,
    },
    {
      name: "fechaInicioVigencia",
      label: "Fecha inicial Vigencia",
      type: "date",
      placeholder: "Ingresa fecha inicial vigencia",
      required: true,
    },
    {
      name: "fechaFinVigencia",
      label: "Fecha final vigencia",
      type: "date",
      placeholder: "Ingresa fecha final vigencia",
      required: true,
    },
    {
      name: "estatus",
      label: "Estatus",
      type: "select",
      options: estatusPeriocidadPago,
      placeholder: "Selecciona una opción",
      required: true,
    },
  ];

  // Función de carga de campos
  const crearCampos = (fields) =>
    fields.map((field) => ({
      ...field,
      defaultValue: "",
    }));

  // Función de actualizado de datos
  const editarCampos = (fields, data) =>
    fields.map((field) => ({
      ...field,
      defaultValue: data[field.name],
    }));

  // Campos para los formularios de creación y edición
  const camposCrear = crearCampos(campos);
  const camposEditar = editarCampos(campos, currentInfo);

  // Metodo para obtener todos las periocidades de pago
  useEffect(() => {
    obtenerNominaPeriocidadPagos(
      `/recursos_humanos/nomina-perocidad-pago/obtener/lista-nomina-perocidad-pago`
    );
  }, []);

  // Actualiza el estado de 'data' cuando hay una nueva respuesta del servidor
  useEffect(() => {
    if (responseNominaPeriocidadPagos) {
      setNominaPeriocidadPagos(responseNominaPeriocidadPagos);
    }
  }, [responseNominaPeriocidadPagos]);

  useEffect(() => {
    if (!loadingNominaPeriocidadPago) {
      if (responseNominaPeriocidadPago) {
        // Mostrar mensaje según sea agregar o actualizar
        if (isEdit) {
          Swal.fire({
            title: "Periocidad de pago actualizada correctamente",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Actualizar el estado con los nuevos datos actualizados
          setNominaPeriocidadPagos((prevData) =>
            prevData.map((item) =>
              item.id === responseNominaPeriocidadPago.id
                ? responseNominaPeriocidadPago
                : item
            )
          );
          setIsEdit(false);
        } else {
          Swal.fire({
            title: "Se guardó la periocidad de pago correctamente",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Agregar el nueva periociad pago
          setNominaPeriocidadPagos((prevData) => [
            ...prevData,
            responseNominaPeriocidadPago,
          ]);
        }

        setTypeRender(0); // Volver a la vista de tabla
      } else if (errorNominaPeriocidadPago) {
        console.log(errorNominaPeriocidadPago);
        Swal.fire({
          title: "Hubo un error al guardar la periocidad de pago",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [
    loadingNominaPeriocidadPago,
    responseNominaPeriocidadPago,
    errorNominaPeriocidadPago,
  ]);

  useEffect(() => {
    if (!loadingNominaPeriocidadPagoEliminado) {
      if (responseNominaPeriocidadPagoEliminado) {
        Swal.fire({
          title: "Se eliminó la periocidad de pago correctamente",
          icon: "success",
          confirmButtonText: "Aceptar",
        });
        setNominaPeriocidadPagos((prevData) =>
          prevData.filter((item) => item.id !== currentInfo.id)
        );
        handleCancel();
      } else if (errorNominaPeriocidadPagoEliminado) {
        console.log(errorNominaPeriocidadPagoEliminado);
        Swal.fire({
          errorNominaPeriocidadPagoEliminado,
          title: "Hubo un error al eliminar la periocidad de pago",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [
    loadingNominaPeriocidadPagoEliminado,
    responseNominaPeriocidadPagoEliminado,
    errorNominaPeriocidadPagoEliminado,
  ]);

  return (
    <>
      <Card
        title={
          typeRender === 1
            ? "Agregar nómina periodidad pago"
            : typeRender === 2
            ? "Editar nómina periocidad pago"
            : "Nómina de pariocidad pago"
        }
        back={typeRender === 1 || typeRender === 2 ? handleBack : null}
        show={typeRender === 0}
      >
        {typeRender === 0 && (
          <Table
            buttonName={"Nuevo periodicad pago"}
            tableDesign={"nomina-periocidad-pagos"}
            data={nominaPeriocidadPagos}
            columns={columns}
            modalNewElement={formAgregar}
          />
        )}
        {typeRender === 1 && (
          <CustomForm
            onSubmit={handleAgregar}
            fields={camposCrear}
            buttonText="Guardar"
          />
        )}
        {typeRender === 2 && (
          <CustomForm
            onSubmit={handleActualizar}
            fields={camposEditar}
            buttonText="Guardar"
          />
        )}
      </Card>
      <CustomModal
        open={openModalEliminar}
        close={handleCancel}
        ok={handleEliminar}
        title={"Eliminar periocidad pago"}
        messageButtonOk={"Eliminar"}
      >
        <p>¿Estás seguro que quieres eliminar la periocidad de pago?</p>
      </CustomModal>
    </>
  );
};

export default NominaPeriocidadPagos;
