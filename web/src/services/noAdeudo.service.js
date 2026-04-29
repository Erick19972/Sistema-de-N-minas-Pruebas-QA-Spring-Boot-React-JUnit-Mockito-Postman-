import { axiosInstance } from "@utils/axios.config";

const noAdeudoPdf = (data) => {
  return axiosInstance
    .post("recursos_humanos/reportes-pagos/pdfNoAdeudoPago", data, {
      responseType: "blob",
    })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const NoAdeudoService = {
  noAdeudoPdf,
};

export default NoAdeudoService;
