import React from 'react';
import './ActualizacionSistema.css';

const ActualizacionsSistema = () => {
    const ultimaDescargaFecha = "--/--/----";
    const ultimaDescargaHora = "--:--";
    const ultimaAplicacionFecha = "--/--/----";
    const ultimaAplicacionHora = "--:--";

    return (
        <div className="actualizacion-sistema-container">
            <div className="content-box">
                <div className="update-section">
                    <button className="update-button">Descargar Actualizaciones</button>
                    <p className="last-update-info">
                        Última versión descargada el día {ultimaDescargaFecha} a las {ultimaDescargaHora}.
                    </p>
                </div>

                <div className="update-section">
                    <button className="update-button">Aplicar Actualizaciones</button>
                    <p className="last-update-info">
                        Última vez aplicada el día {ultimaAplicacionFecha} a las {ultimaAplicacionHora}.
                    </p>
                </div>
            </div>
        </div>
    );
};

export default ActualizacionsSistema;
