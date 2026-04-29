import { axiosInstance } from "@utils/axios.config";

const getDiasFestivos = async () => { 
    return axiosInstance
    .get("recursos_humanos/asistencias/dias-festivos")
    .then((response)=>{
        return response.data;
    })
    .catch((err)=>{
        console.error(err);
        return [];
    })
}

const getDiaFestivoById = async (id) =>{
    return axiosInstance
    .get(`recursos_humanos/asistencias/dias-festivos/${id}`)
    .then((response)=>{
        return response.data;
    })
    .catch((err)=>{
        console.error(err);
        return [];
    })
}

const deleteDiaFestivo = async (id) =>{
    return axiosInstance.delete(
        `recursos_humanos/asistencias/dias-festivos/${id}`
    );
}

const updateDiaFestivo = async (id,data) =>{
    return axiosInstance
    .put(
        `recursos_humanos/asistencias/dias-festivos/${id}`,data
    )
    .then((response) =>{
        return {mensaje: response.mensaje, status: response.status};
    })
    .catch((err)=>{
        console.error(err);
        return { status: response.status }
    });
}

const createDiaFestivo = async (data) =>{
    return axiosInstance.post(
        "recursos_humanos/asistencias/dias-festivos",data
    );
}

const CalendarioService = {
    getDiasFestivos,
    getDiaFestivoById,
    deleteDiaFestivo,
    updateDiaFestivo,
    createDiaFestivo,

}

export default CalendarioService;