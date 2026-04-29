import { axiosInstance } from "@utils/axios.config";

const getJustificantes = async () =>{
    return axiosInstance
    .get("recursos_humanos/catalogos/tipos-justificantes")
    .then((response)=>{
        return response.data;
    })
    .catch((err)=>{
        console.error(err);
        return[];
    })
}

const JustificantesService = {
    getJustificantes,
};

export default JustificantesService;