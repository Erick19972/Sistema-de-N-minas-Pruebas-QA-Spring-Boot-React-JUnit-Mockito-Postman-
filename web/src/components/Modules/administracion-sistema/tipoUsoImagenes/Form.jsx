import { useState } from "react";
import Card from "@utilitiesComponents/card/Card";
import FormField from "@common/FormField";
import ImagenesService from "@services/imagenesSistema.service";
import { loadHook as loadState } from "@utils/lattice-design";
import Swal from "sweetalert2";
import { useNavigate } from "react-router-dom";

const FormularioTipoUsoImagenes = () => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = loadState("useLoader");

  const [formData, setFormData] = useState({
    usoDescripcion: "",
    nombreArchivo: "",
    alto: "",
    ancho: "",
    nombrePantalla: "",
    nombreSeccion: "",
  });

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    if (name === "usoDescripcion") {
      const sugerenciaNombre = value
        .toLowerCase() 
        .trim() 
        .replace(/\s+/g, "_"); 
      const previousSuggested = formData.usoDescripcion
        .toLowerCase()
        .trim()
        .replace(/\s+/g, "_");
      
      const isFilenameManuallyEdited = formData.nombreArchivo !== '' && formData.nombreArchivo !== previousSuggested;
      if (!isFilenameManuallyEdited) {
        setFormData((prevData) => ({
          ...prevData,
          usoDescripcion: value,
          nombreArchivo: sugerenciaNombre,
        }));
      } else {
        setFormData((prevData) => ({
          ...prevData,
          usoDescripcion: value,
        }));
      }
    } else {
      setFormData((prevData) => ({
        ...prevData,
        [name]: value,
      }));
    }
  };

  const handleSubmit = () => {
    const formValues = Object.values(formData);
    const hayCampoVacio = formValues.some(value => String(value).trim() === "");

    if (hayCampoVacio) {
      Swal.fire({
        icon: "warning",
        title: "Campos Incompletos",
        text: "Por favor, llena todos los campos para poder guardar.",
      });
      return;
    }
    
    setIsLoading(true);
    ImagenesService.createTipoUsoImagenes(formData)
      .then((response) => {
        Swal.fire({
          icon: "success",
          title: response.data.mensaje,
          showConfirmButton: false,
          timer: 2000,
        }).then(() => {
          navigate("/administracion-de-sistema/tipos-uso-imagenes");
        });
      })
      .catch((err) => {
        console.error(err);
        Swal.fire({
          icon: "error",
          title: "Ocurrió un error al intentar guardar",
          text: "Por favor, revise la consola.",
          showConfirmButton: false,
          timer: 2000,
        });
      })
      .finally(() => {
        setIsLoading(false);
      });
  };

  return (
    <Card title="Formulario Tipo Uso Imágenes">
      <FormField
        label="Descripción"
        placeholder="Añade una descripción"
        name="usoDescripcion"
        value={formData.usoDescripcion}
        onChange={handleInputChange}
      />
      <FormField
        label="Nombre Archivo"
        placeholder="Nombre Archivo"
        name="nombreArchivo"
        value={formData.nombreArchivo}
        onChange={handleInputChange}
      />
      <FormField
        label="Alto (px)"
        placeholder="Añade un alto en pixeles"
        name="alto"
        value={formData.alto}
        onChange={handleInputChange}
        allowedChars="numerico"
        maxLength={10}
      />
      <FormField
        label="Ancho (px)"
        placeholder="Añade un ancho en pixeles"
        name="ancho"
        value={formData.ancho}
        onChange={handleInputChange}
        allowedChars="numerico"
        maxLength={10}
      />
      <FormField
        label="Nombre Pantalla"
        placeholder="Añade un nombre"
        name="nombrePantalla"
        value={formData.nombrePantalla}
        onChange={handleInputChange}
      /> 
      <FormField
        label="Nombre Sección"
        placeholder="Añade un sección"
        name="nombreSeccion"
        value={formData.nombreSeccion}
        onChange={handleInputChange}
      /> 

     <div className="d-flex justify-content-end gap-2 mt-4">
        <button 
          className="btn btn-secondary" 
          onClick={() => navigate("/administracion-de-sistema/tipos-uso-imagenes")}
          disabled={isLoading}
        >
          Cancelar
        </button>
        <button 
          className="btn btn-primary" 
          onClick={handleSubmit}
          disabled={isLoading}
        >
          {isLoading ? "Guardando..." : "Guardar"}
        </button>
      </div>
    </Card>
  );
};

export default FormularioTipoUsoImagenes;
