import { axiosInstance } from "@utils/axios.config";

const getTipoTramite = async () => {
    return axiosInstance
        .get("recursos_humanos/api/tipo-tramite")
        .then((response) => {
            return response.data;
        })
        .catch((err) => {
            console.error(err);
            return [];
        });
};

const getTiposMovimiento = async () => {
    return axiosInstance
        .get("recursos_humanos/api/tipo-movimiento")
        .then((response) => {
            return response.data;
        })
        .catch((err) => {
            console.error(err);
            return [];
        });
};

const CatalogosService = {
    getTipoTramite,
    getTiposMovimiento,
};

export default CatalogosService;
