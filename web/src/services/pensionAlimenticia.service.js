import { axiosInstance } from "@utils/axios.config";

const updatePensionAlimenticia = async (id, data) => {
    return axiosInstance.put(
        `recursos_humanos/api/pension-alimenticia/${id}`,
        data
    );
}