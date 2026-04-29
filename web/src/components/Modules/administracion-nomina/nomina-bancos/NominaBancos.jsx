import { useEffect, useState } from "react";
import Card from "../../../utilities/card/Card";
import Table from "../../../utilities/table/Table";
import CustomForm from "../../../utilities/form/CustomForm";
import CustomModal from "../../../utilities/modal/CustomModal";
import useGetRequest from "../../../../hooks/useGetRequest";
import usePostRequest from "../../../../hooks/usePostRequest";
import "./nominaBancos.css";
import { Dropdown, Space, Button } from "antd";
import { CgMoreVertical } from "react-icons/cg";
import Swal from "sweetalert2";

const NominaBancos = () => {
  const [nominaBanco, setNominaBanco] = useState([]);
  const [isEdit, setIsEdit] = useState(false);

  // Estado para controlar la visibilidad del modal de eliminación
  const [openModalEliminar, setOpenModalEliminar] = useState(false);

  // Estado para manejar la información actual de un banco en edición/eliminación
  const [currentInfo, setCurrentInfo] = useState(false);

  // Estado para manejar el tipo de renderización (0 = tabla, 1 = agregar, 2 = editar)
  const [typeRender, setTypeRender] = useState(0);

  // Custom hooks
  const { getData: obtenerNominaBancos, response: responseNominaBancos } =
    useGetRequest();

  const {
    postData: agregarNominaBanco,
    response: responseNominaBanco,
    loading: loadingNominaBanco,
    error: errorNominaBanco,
  } = usePostRequest();

  const {
    postData: eliminarNominaBanco,
    response: responseNominaBancoEliminado,
    loading: loadingNominaBancoEliminado,
    error: errorNominaBancoEliminado,
  } = usePostRequest();

  const estatusBanco = [
    { label: "Activo", value: 1 },
    { label: "Inactivo", value: 2 },
  ];

  // Muestra el formulario para agregar un nuevo banco.
  const showFormAgregar = () => {
    setTypeRender(1);
  };

  const formAgregar = () => {
    return showFormAgregar();
  };

  // Muestra el formulario para editar un banco
  const showFormActualizar = (info) => {
    console.log(info);
    setCurrentInfo(info);
    setTypeRender(2);
  };

  // Muestra el modal de confirmación para eliminar un banco
  const showModalEliminar = (info) => {
    setCurrentInfo(info);
    setOpenModalEliminar(true);
  };

  // Envía los datos del formulario para agregar un nuevo banco
  const handleAgregar = async (nominaBanco) => {
    agregarNominaBanco(
      `/recursos_humanos/nomina-bancos/guardar-nomina-bancos`,
      nominaBanco
    );
  };

  const handleActualizar = async (tipoNomina) => {
    // Envía los datos al servidor
    agregarNominaBanco(
      `/recursos_humanos/nomina-bancos/actualizar-nomina-banco`,
      tipoNomina
    );
  };

  // Envía el id nomina para eliminarlo
  const handleEliminar = () => {
    eliminarNominaBanco(
      `/recursos_humanos/nomina-bancos/eliminar/eliminar-nomina-nomina/${currentInfo.id}`
    );
  };

  // Metodo para cancelar la eliminacion de banco
  const handleCancel = () => {
    setOpenModalEliminar(false);
  };

  const handleBack = () => {
    setTypeRender(0);
  };

  // Creacion de columnas para la tabla
  const columns = [
    {
      header: "Clave interna",
      accessorKey: "clave",
      filterFn: "includesString",
    },
    {
      header: "Descripcion",
      accessorKey: "descripcion",
      filterFn: "includesString",
    },
    {
      header: "Razon Social",
      accessorKey: "nombreRazonSocial",
      filterFn: "includesString",
    },
    {
      header: "Fecha Inicio",
      accessorKey: "fechaInicio",
      filterFn: "includesString",
    },
    {
      header: "Fecha Final",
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
      placeholder: "Ingresa calve de banco",
      required: true,
    },
    {
      name: "descripcion",
      label: "Descripción banco",
      type: "text",
      placeholder: "Ingresa descripción banco",
      required: true,
    },
    {
      name: "nombreRazonSocial",
      label: "Razon social",
      type: "text",
      placeholder: "Ingresa razon social",
      required: true,
      maxLength: "200",
    },
    {
      name: "fechaInicio",
      label: "Fecha inicial",
      type: "date",
      placeholder: "Ingresa fecha inicial",
      required: true,
    },
    {
      name: "fechaFin",
      label: "Fecha final",
      type: "date",
      placeholder: "Ingresa fecha final",
      required: true,
    },
    {
      name: "estatus",
      label: "Estatus",
      type: "select",
      options: estatusBanco,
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

  // Metodo para obtener todos los bancos
  useEffect(() => {
    obtenerNominaBancos(
      `/recursos_humanos/nomina-bancos/obtener/lista-nomina-bancos`
    );
  }, []);

  // Actualiza el estado de 'data' cuando hay una nueva respuesta del servidor
  useEffect(() => {
    if (responseNominaBancos) {
      setNominaBanco(responseNominaBancos);
    }
  }, [responseNominaBancos]);

  useEffect(() => {
    if (!loadingNominaBanco) {
      if (responseNominaBanco) {
        // Mostrar mensaje según sea agregar o actualizar
        if (isEdit) {
          Swal.fire({
            title: "Banco actualizado correctamente",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Actualizar el estado con los nuevos datos actualizados
          setNominaBanco((prevData) =>
            prevData.map((item) =>
              item.id === responseNominaBanco.id ? responseNominaBanco : item
            )
          );
          setIsEdit(false);
        } else {
          Swal.fire({
            title: "Se guardó el banco correctamente",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Agregar el nuevo banco
          setNominaBanco((prevData) => [...prevData, responseNominaBanco]);
        }

        setTypeRender(0); // Volver a la vista de tabla
      } else if (errorNominaBanco) {
        console.log(errorNominaBanco);
        Swal.fire({
          title: "Hubo un error al guardar el banco",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [loadingNominaBanco, responseNominaBanco, errorNominaBanco]);

  useEffect(() => {
    if (!loadingNominaBancoEliminado) {
      if (responseNominaBancoEliminado) {
        Swal.fire({
          title: "Se eliminó el banco correctamente",
          icon: "success",
          confirmButtonText: "Aceptar",
        });
        setNominaBanco((prevData) =>
          prevData.filter((item) => item.id !== currentInfo.id)
        );
        handleCancel();
      } else if (errorNominaBancoEliminado) {
        console.log(errorNominaBancoEliminado);
        Swal.fire({
          errorNominaBancoEliminado,
          title: "Hubo un error al eliminar el banco",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [
    loadingNominaBancoEliminado,
    responseNominaBancoEliminado,
    errorNominaBancoEliminado,
  ]);

  return (
    <>
      <Card
        title={
          typeRender === 1
            ? "Agregar nómina banco"
            : typeRender === 2
            ? "Editar nómina banco"
            : "Nómina de bancos"
        }
        back={typeRender === 1 || typeRender === 2 ? handleBack : null}
        show={typeRender === 0}
      >
        {typeRender === 0 && (
          <Table
            buttonName={"Nuevo banco"}
            tableDesign={"nomina-bancos"}
            data={nominaBanco}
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
        title={"Eliminar banco"}
        messageButtonOk={"Eliminar"}
      >
        <p>¿Estás seguro que quieres eliminar el banco?</p>
      </CustomModal>
    </>
  );
};

export default NominaBancos;
