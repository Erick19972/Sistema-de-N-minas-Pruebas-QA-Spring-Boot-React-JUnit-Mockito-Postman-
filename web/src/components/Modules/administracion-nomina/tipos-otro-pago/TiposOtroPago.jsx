/* eslint-disable no-unused-vars */
// eslint-disable-next-line no-unused-vars
import React, { useEffect, useState } from "react";
import Card from "../../../utilities/card/Card";
import Table from "../../../utilities/table/Table";
import CustomForm from "../../../utilities/form/CustomForm";
import CustomModal from "../../../utilities/modal/CustomModal";
import useGetRequest from "../../../../hooks/useGetRequest";
import usePostRequest from "../../../../hooks/usePostRequest";
//import "./centrosDeTrabajo.css";
import { IconButton } from "@mui/material";
import { Dropdown, Space } from "antd";
import { CgEditBlackPoint, CgCloseR } from "react-icons/cg";
import Swal from "sweetalert2";

const TiposOtroPago = () => {
  const [tiposOtroPago, setTiposOtroPago] = useState([]);
  const [isEdit, setIsEdit] = useState(false);

  // Estado para controlar la visibilidad del modal de eliminación
  const [openModalEliminar, setOpenModalEliminar] = useState(false);

  // Estado para manejar la información actual de un centro de trabajo en edición/eliminación
  const [currentInfo, setCurrentInfo] = useState(false);

  // Estado para manejar el tipo de renderización (0 = tabla, 1 = agregar, 2 = editar)
  const [typeRender, setTypeRender] = useState(0);

  // Custom hooks
  const {
    getData: obtenerTiposOtroPago,
    loading: loadingTiposOtroPagoObtenidos,
    error: errorTiposOtroPagoObtenidos,
    response: responseTiposOtroPagoObtenidos,
  } = useGetRequest();

  const {
    postData: agregarTipoOtroPago,
    response: responseTipoOtroPagoAgregado,
    loading: loadingTipoOtroPagoAgregado,
    error: errorTipoOtroPagoAgregado,
  } = usePostRequest();

  const {
    postData: eliminarTipoOtroPago,
    response: responseTipoOtroPagoEliminado,
    loading: loadingTipoOtroPagoEliminado,
    error: errorTipoOtroPagoEliminado,
  } = usePostRequest();

  // Muestra el formulario para agregar un nuevo tipo OtroPago.
  const showFormAgregar = () => {
    setTypeRender(1);
  };

  const formAgregar = () => {
    return showFormAgregar();
  };

  // Muestra el formulario para editar un tipo OtroPago existente.
  const showFormActualizar = (info) => {
    setCurrentInfo(info);
    setTypeRender(2);
  };

  // Muestra el modal de confirmación para eliminar .
  const showModalEliminar = (info) => {
    setCurrentInfo(info);
    setOpenModalEliminar(true);
  };

  // Envía los datos del formulario para agregar un nuevo tipo de OtroPago
  const handleAgregar = async (tipoOtroPago) => {
    agregarTipoOtroPago(
      `/recursos_humanos/nomina-tipos-otro-pago/guardarTiposOtroPago`,
      tipoOtroPago
    );
  };

  const handleActualizar = async (tipoOtroPago) => {
    // Asegúrate de incluir el id de TipoOtroPago en los datos que se envían
    const tipoOtroPagoActualizado = {
      ...tipoOtroPago,
      id: currentInfo.id,
    };

    setIsEdit(true);

    // Envía los datos al servidor
    agregarTipoOtroPago(
      `/recursos_humanos/nomina-tipos-otro-pago/guardarTiposOtroPago`,
      tipoOtroPagoActualizado
    );
  };

  // Envía el id del centro de trabajo para eliminarlo
  const handleEliminar = () => {
    console.log(currentInfo);
    eliminarTipoOtroPago(
      `/recursos_humanos/nomina-tipos-otro-pago/eliminarTiposOtroPagoPorId/${currentInfo.id}`
    );
  };

  // Cancela la eliminación y cierra el modal de confirmación.
  const handleCancel = () => {
    setOpenModalEliminar(false);
  };

  const handleBack = () => {
    setTypeRender(0);
  };

  // Definición de columnas de la tabla
  const columns = [
    {
      header: "#",
      accessorKey: "id",
      filterFn: "inNumberRange",
    },
    {
      header: "Clave SAT",
      accessorKey: "clave",
      filterFn: "includesString",
    },
    {
      header: "Descripción",
      accessorKey: "descripcion",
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
              <a onClick={() => showFormActualizar(row.original)}>
                <i className="bi bi-pencil" /> Editar
              </a>
            ),
            key: "1",
          },
          {
            label: (
              <a onClick={() => showModalEliminar(row.original)}>
                <i className="bi bi-trash3" /> Eliminar
              </a>
            ),
            key: "2",
          },
        ];

        return (
          <div>
            <a onClick={() => showFormActualizar(row.original)}>
              <Space>
                <IconButton type="link" className="button-options">
                  <CgEditBlackPoint />
                </IconButton>
              </Space>
            </a>
            &nbsp;
            <a onClick={() => showModalEliminar(row.original)}>
              <Space>
                <IconButton type="link" className="button-options">
                  <CgCloseR />
                </IconButton>
              </Space>
            </a>
          </div>
        );
      },
    },
  ];

  // Campos del formulario
  const campos = [
    {
      name: "clave",
      label: "Clave SAT",
      type: "text",
      placeholder: "Ingresa la clave del tipo de otro pago",
      required: true,
    },
    {
      name: "descripcion",
      label: "Descripción",
      type: "text",
      placeholder: "Ingresa la descripción del tipo de otro pago",
      required: true,
    },
  ];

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

  // Campos para los formularios de creación y edición
  const camposCrear = crearCampos(campos);
  const camposEditar = editarCampos(campos, currentInfo);

  // Hook para obtener los datos de los centros de trabajo cuando se monta el componente
  useEffect(() => {
    obtenerTiposOtroPago(
      `/recursos_humanos/nomina-tipos-otro-pago/obtenerTiposOtroPago`
    );
  }, []);

  // Actualiza el estado de 'data' cuando hay una nueva respuesta del servidor
  useEffect(() => {
    if (responseTiposOtroPagoObtenidos) {
      setTiposOtroPago(responseTiposOtroPagoObtenidos);
    }
  }, [responseTiposOtroPagoObtenidos]);

  useEffect(() => {
    if (!loadingTipoOtroPagoAgregado) {
      if (responseTipoOtroPagoAgregado) {
        // Mostrar mensaje según sea agregar o actualizar
        if (isEdit) {
          Swal.fire({
            title: "Tipo de otro pago actualizado correctamente",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Actualizar el estado con los nuevos datos actualizados
          setTiposOtroPago((prevData) =>
            prevData.map((item) =>
              item.id === responseTipoOtroPagoAgregado.id
                ? responseTipoOtroPagoAgregado
                : item
            )
          );
          setIsEdit(false);
        } else {
          Swal.fire({
            title: "Se guardó el tipo de otro pago",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Agregar el nuevo tipo al estado
          setTiposOtroPago((prevData) => [
            ...prevData,
            responseTipoOtroPagoAgregado,
          ]);
        }

        setTypeRender(0); // Volver a la vista de tabla
      } else if (errorTipoOtroPagoAgregado) {
        console.log(errorTipoOtroPagoAgregado);
        Swal.fire({
          title: "Hubo un error al guardar el tipo de otro pago",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [
    loadingTipoOtroPagoAgregado,
    responseTipoOtroPagoAgregado,
    errorTipoOtroPagoAgregado,
  ]);

  useEffect(() => {
    if (!loadingTipoOtroPagoEliminado) {
      if (responseTipoOtroPagoEliminado) {
        Swal.fire({
          title: "Se eliminó el tipo de otro pago",
          icon: "success",
          confirmButtonText: "Aceptar",
        });
        setTiposOtroPago((prevData) =>
          prevData.filter((item) => item.id !== currentInfo.id)
        );
        handleCancel();
      } else if (errorTipoOtroPagoEliminado) {
        console.log(errorTipoOtroPagoEliminado);
        Swal.fire({
          title: "Hubo un error al eliminar el tipo de otro pago",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [
    loadingTipoOtroPagoEliminado,
    responseTipoOtroPagoEliminado,
    errorTipoOtroPagoEliminado,
  ]);

  return (
    <>
      <Card
        title={
          typeRender === 1
            ? "Agregar tipo de otro pago"
            : typeRender === 2
            ? "Editar tipo de ptro pago"
            : "Tipos de otro pago"
        }
        back={typeRender === 1 || typeRender === 2 ? handleBack : null}
        show={typeRender === 0}
      >
        {typeRender === 0 && (
          <Table
            buttonName={"Nuevo tipo de otro pago"}
            tableDesign={"tipos-otropago"}
            data={tiposOtroPago}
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
        title={"Eliminar tipo de otro pago"}
        messageButtonOk={"Eliminar"}
      >
        <p>¿Estás seguro que quieres eliminar el tipo de otro pago?</p>
      </CustomModal>
    </>
  );
};

export default TiposOtroPago;
