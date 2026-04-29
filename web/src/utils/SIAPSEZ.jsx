let SIAPSEZ_Configuracion = {
    desarrollo: true,
    localAuth: false
}

export const SIAPSEZ = {
    auth: {
        getUsuario: ()=>{
            let currentUsuario = localStorage.getItem("SIAPSEZ-usuario")
            if(currentUsuario != null){
                return JSON.parse(currentUsuario)
            } else {
                if(SIAPSEZ_Configuracion.desarrollo == true){
                    console.log("Usuario SIAPSEZ no existe:", localStorage.getItem("SIAPSEZ-usuario"))
                }
            }
        },
        login: (usuario) => {
            let currentLocalStorage = JSON.parse(localStorage.getItem("SIAPSEZ-usuario"))
            if(currentLocalStorage == null){
                localStorage.setItem("SIAPSEZ-usuario", JSON.stringify(usuario)); 
                SIAPSEZ_Configuracion.localAuth = true
                // console.log("Nuevo Usuario SIAPSEZ:", localStorage.getItem("SIAPSEZ-usuario"));
            } else {
                console.log("Usuario SIAPSEZ ya existe:", currentLocalStorage);
            }
        },
        logout: () => {
            let currentLocalStorage = localStorage.getItem("SIAPSEZ-usuario")
            if(currentLocalStorage != null){
                localStorage.setItem("SIAPSEZ-usuario", null) 
                SIAPSEZ_Configuracion.localAuth = false
                console.log("Usuario SIAPSEZ desautenticado:", localStorage.getItem("SIAPSEZ-usuario"));
            } else {
                console.log("Usuario SIAPSEZ no existe:", localStorage.getItem("SIAPSEZ-usuario"));
            }
        },
        isLocalAuth: () => {
            return SIAPSEZ_Configuracion.localAuth
        },

        // Old Functions
        setLocalAuth: (value) => {
            localStorage.setItem("localAuth", value ? "true" : "false");
        },
        clearLocalAuth: () => {
            localStorage.removeItem("localAuth");
        },
    },
};
