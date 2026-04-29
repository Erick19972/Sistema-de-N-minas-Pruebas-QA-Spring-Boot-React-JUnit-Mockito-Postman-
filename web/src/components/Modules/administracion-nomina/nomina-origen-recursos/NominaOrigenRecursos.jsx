import { useEffect, useState } from "react";
import Card from "../../../utilities/card/Card";
import Table from "../../../utilities/table/Table";
import CustomForm from "../../../utilities/form/CustomForm";
import CustomModal from "../../../utilities/modal/CustomModal";
import useGetRequest from "../../../../hooks/useGetRequest";
import usePostRequest from "../../../../hooks/usePostRequest";
import "./nominaOrigenRecursos.css";
import { Dropdown, Space, Button } from "antd";
import { CgMoreVertical } from "react-icons/cg";
import Swal from "sweetalert2";

const NominaOrigenRecursos = () => {
  const [nominaOrigenRecursos, setNominaOrigenRecursos] = useState([]);
  const [isEdit, setIsEdit] = useState(false);

  // Estado para controlar la visibilidad del modal de eliminación
  const [openModalEliminar, setOpenModalEliminar] = useState(false);

  // Estado para manejar la información actual de un banco en edición/eliminación
  const [currentInfo, setCurrentInfo] = useState(false);

  // Estado para manejar el tipo de renderización (0 = tabla, 1 = agregar, 2 = editar)
  const [typeRender, setTypeRender] = useState(0);

  // Custom hooks
  const {
    getData: obtenerNominaOrigenRecursos,
    response: responseNominaOrigenRecursos,
  } = useGetRequest();

  const {
    postData: agregarNominaOrigenRecurso,
    response: responseNominaOrigenRecurso,
    loading: loadingNominaOrigenRecurso,
    error: errorNominaOrigenRecurso,
  } = usePostRequest();

  const {
    postData: eliminarNominaOrigenRecurso,
    response: responseNominaOrigenRecursoEliminado,
    loading: loadingNominaOrigenRecursoEliminado,
    error: errorNominaOrigenRecursoEliminado,
  } = usePostRequest();

  const estatusOrigenRecurso = [
    { label: "Activo", value: 1 },
    { label: "Inactivo", value: 2 },
  ];

  // Muestra el formulario para agregar un nuevo origen recurso.
  const showFormAgregar = () => {
    setTypeRender(1);
  };

  const formAgregar = () => {
    return showFormAgregar();
  };

  // Muestra el formulario para editar un origen recurso
  const showFormActualizar = (info) => {
    setCurrentInfo(info);
    setTypeRender(2);
  };

  // Muestra el modal de confirmación para eliminar un origen recurso
  const showModalEliminar = (info) => {
    setCurrentInfo(info);
    setOpenModalEliminar(true);
  };

  // Envía los datos del formulario para agregar un nuevo origen recurso
  const handleAgregar = async (nominaOrigenRecurso) => {
    agregarNominaOrigenRecurso(
      `/recursos_humanos/nomina-origen-recurso/guardar-nomina-origen-recurso`,
      nominaOrigenRecurso
    );
  };

  const handleActualizar = async (nominaOrigenRecurso) => {
    // Envía los datos al servidor
    agregarNominaOrigenRecurso(
      `/recursos_humanos/nomina-origen-recurso/actualizar-nomina-origen-recurso`,
      nominaOrigenRecurso
    );
  };

  // Envía el id ogigen recurso para eliminarlo
  const handleEliminar = () => {
    eliminarNominaOrigenRecurso(
      `/recursos_humanos/nomina-origen-recurso/eliminar/eliminar-nomina-nomina/${currentInfo.id}`
    );
  };

  // Metodo para cancelar la eliminacion de origen recurso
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
      header: "Origen Recurso",
      accessorKey: "origenRecurso",
      filterFn: "includesString",
    },
    {
      header: "Descripcion",
      accessorKey: "descripcion",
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
      placeholder: "Ingresa calve de origen recurso",
      required: true,
    },
    {
      name: "origenRecurso",
      label: "Origen recurso",
      type: "text",
      placeholder: "Ingresa origen recurso",
      required: true,
      maxLength: "200",
    },
    {
      name: "descripcion",
      label: "Descripción banco",
      type: "text",
      placeholder: "Ingresa descripción banco",
      required: true,
    },
    {
      name: "estatus",
      label: "Estatus",
      type: "select",
      options: estatusOrigenRecurso,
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
    obtenerNominaOrigenRecursos(
      `/recursos_humanos/nomina-origen-recurso/obtener/lista-nomina-origen-recurso`
    );
  }, []);

  // Actualiza el estado de 'data' cuando hay una nueva respuesta del servidor
  useEffect(() => {
    if (responseNominaOrigenRecursos) {
      setNominaOrigenRecursos(responseNominaOrigenRecursos);
    }
  }, [responseNominaOrigenRecursos]);

  useEffect(() => {
    if (!loadingNominaOrigenRecurso) {
      if (responseNominaOrigenRecurso) {
        // Mostrar mensaje según sea agregar o actualizar
        if (isEdit) {
          Swal.fire({
            title: "Origen recurso actualizado correctamente",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Actualizar el estado con los nuevos datos actualizados
          setNominaOrigenRecursos((prevData) =>
            prevData.map((item) =>
              item.id === responseNominaOrigenRecurso.id
                ? responseNominaOrigenRecurso
                : item
            )
          );
          setIsEdit(false);
        } else {
          Swal.fire({
            title: "Se guardó el origen recurso correctamente",
            icon: "success",
            confirmButtonText: "Aceptar",
          });

          // Agregar el nuevo origen recurso
          setNominaOrigenRecursos((prevData) => [
            ...prevData,
            responseNominaOrigenRecurso,
          ]);
        }

        setTypeRender(0); // Volver a la vista de tabla
      } else if (errorNominaOrigenRecurso) {
        console.log(errorNominaOrigenRecurso);
        Swal.fire({
          title: "Hubo un error al guardar el origen recurso",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [
    loadingNominaOrigenRecurso,
    responseNominaOrigenRecurso,
    errorNominaOrigenRecurso,
  ]);

  useEffect(() => {
    if (!loadingNominaOrigenRecursoEliminado) {
      if (responseNominaOrigenRecursoEliminado) {
        Swal.fire({
          title: "Se eliminó el origen recurso correctamente",
          icon: "success",
          confirmButtonText: "Aceptar",
        });
        setNominaOrigenRecursos((prevData) =>
          prevData.filter((item) => item.id !== currentInfo.id)
        );
        handleCancel();
      } else if (errorNominaOrigenRecursoEliminado) {
        console.log(errorNominaOrigenRecursoEliminado);
        Swal.fire({
          errorNominaOrigenRecursoEliminado,
          title: "Hubo un error al eliminar el origen recurso",
          icon: "error",
          confirmButtonText: "Cerrar",
        });
      }
    }
  }, [
    loadingNominaOrigenRecursoEliminado,
    responseNominaOrigenRecursoEliminado,
    errorNominaOrigenRecursoEliminado,
  ]);

  return (
    <>
      <Card
        title={
          typeRender === 1
            ? "Agregar nómina origen recurso"
            : typeRender === 2
            ? "Editar nómina origen recurso"
            : "Nómina de origen recursos"
        }
        back={typeRender === 1 || typeRender === 2 ? handleBack : null}
        show={typeRender === 0}
      >
        {typeRender === 0 && (
          <Table
            buttonName={"Nuevo origen recurso"}
            tableDesign={"nomina-origen-recursos"}
            data={nominaOrigenRecursos}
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
        title={"Eliminar origen recurso"}
        messageButtonOk={"Eliminar"}
      >
        <p>¿Estás seguro que quieres eliminar el origen recurso?</p>
      </CustomModal>
    </>
  );
};

export default NominaOrigenRecursos;
