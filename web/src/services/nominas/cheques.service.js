import { axiosInstance } from "@utils/axios.config";

const getCheques = (params) => {
  return axiosInstance.get("recursos_humanos/api/cheques/buscar", { params });
};

const asignarCheque = (data) => {
  return axiosInstance.post("recursos_humanos/api/cheques/asignar", data);
};

const reasignarCheque = (idCheque, data) => {
  return axiosInstance.post(
    `recursos_humanos/api/cheques/reasignar/${idCheque}`,
    data
  );
};

const cancelarCheque = (idCheque, data) => {
  return axiosInstance.put(
    `recursos_humanos/api/cheques/cancelar/${idCheque}`,
    data
  );
};

export const ChequeService = { getCheques, asignarCheque, reasignarCheque, cancelarCheque };
