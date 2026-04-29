import { axiosInstance } from "@utils/axios.config"; // Asegúrate de importar tu instancia
import { useCallback, useEffect } from "react";
import { sendAuditLog } from "../services/auditService";

export const useAuditLog = () => {
  return useCallback((params) => {
    sendAuditLog(params);
  }, []);
};

export const formulario = () => {
  const [field1, setField1] = React.useState("");
  const [field2, setField2] = React.useState("");

  useEffect(() => {
    const fetchFields = () => {
      setField1("valor1");
      setField2("valor2");
    };
    fetchFields();
  }, []); 

  const submitData = async (e) => {
    e.preventDefault(); 
    const formData = new FormData(e.target);
    const data = Object.fromEntries(formData.entries());

    const dataToSend = {
      field1: data.field1,
      field2: data.field2,
    };

    try {
      const response = await axiosInstance.post("/api/submit", dataToSend);

      console.log("Success:", response.data);

      sendAuditLog({
        accion: "submit",
        detalle: "Form submitted successfully",
        datoNuevo: dataToSend,
        datoAnterior: { field1, field2 },
      });
    } catch (error) {
      console.error("Error:", error.response || error);
    }
  };

  return (
    <form onSubmit={submitData}>
      <input defaultValue={field1} type="text" name="field1" />
      <input defaultValue={field2} type="text" name="field2" />
      <button type="submit">Submit</button>
    </form>
  );
};
