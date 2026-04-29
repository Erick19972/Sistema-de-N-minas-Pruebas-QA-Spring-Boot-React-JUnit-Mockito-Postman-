import React, { useEffect, useState } from "react";
import Card from "../../../utilities/card/Card";
import CustomForm from "../../../utilities/form/CustomForm";
import fupService from "../../../../services/fupService";

const fup = () => {
    const [showInputs, setShowInputs] = useState(false);
    const [doc1, setDoc1] = useState(null);
    const [doc2, setDoc2] = useState(null);
    const [disButton, setDisButton] = useState(true);
    const [personTypeOptions, setPersonTypeOptions] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const opciones = [
        {value: "1", label: "Maestro"},
        {value: "2", label: "Intendencia"}

    ]

    useEffect(() => {
        fetchOptions();
    }, []);

    useEffect(() => {
        if (doc1 && doc2) setDisButton(false);
    }, [doc1, doc2]);

    const fetchOptions = async () => {
        try {
            setLoading(true);
            // TODO: esto ya esta correctamente configurado, falta probar con el back levantado

            // const options = await fupService.getOptions();
            // const formattedOptions = options.map(opcion => ({
            //     value: opcion.id,
            //     label: opcion.nombre
            // }));
            setPersonTypeOptions(opciones);
        } catch (err) {
            setError('Error al cargar las opciones');
            console.error('Error:', err);
        } finally {
            setLoading(false);
        }
    };

    const handleFileChange = async (event) => {
        const selectedFile = event.target.files[0];

        if (selectedFile) {
            try {
                await fupService.getDocument(selectedFile);
                setDoc1(selectedFile);
            } catch (error) {
                alert(error.response?.data || "Error al cargar el archivo");
                event.target.value = '';
            }
        }
    };

    const handleFile2Change = async (event) => {
        const selectedFile = event.target.files[0];

        if (selectedFile) {
            try {
                await fupService.getDocument(selectedFile);
                setDoc2(selectedFile);
            } catch (error) {
                alert(error.response?.data || "Error al cargar el archivo");
                event.target.value = ''; 
            }
        }
    };

    const handleSubmitDoc = async () => {
        try {
            alert('Archivos cargados con éxito.');
        } catch (error) {
            alert('Error al procesar los documentos');
            console.error('Error:', error);
        }
    };

    const handleShow = () => {
        setShowInputs(true);
    };

    const datosTrabajador = [
        {
            name: "tipoTrabajdor",
            label: "Tipo de trabajador",
            type: "select",
            options: personTypeOptions,
            placeholder: "Selecciona un tipo de trabajador",
            required: true,
        },
    ];

    const crearCampos = (fields) =>
        fields.map((field) => ({
            ...field,
            defaultValue: "",
        }));

    const camposCrearFup = crearCampos(datosTrabajador);

    if (loading) {
        return <div>Cargando...</div>;
    }

    if (error) {
        return <div>{error}</div>;
    }

    return (
        <div>
            <Card title={'Generación de FUP'}>
                <CustomForm
                    fields={camposCrearFup}
                    buttonText="Cargar documentos"
                    disabled={disButton}
                    onChange={handleShow}
                    action={handleSubmitDoc}
                />
                {showInputs && (
                    <div>
                        <div>
                            <p>Documento 1</p>
                            <input 
                                type="file" 
                                accept="application/pdf" 
                                onChange={handleFileChange}
                            />
                        </div>
                        <div>
                            <p>Documento 2</p>
                            <input 
                                type="file" 
                                accept="application/pdf" 
                                onChange={handleFile2Change}
                            />
                        </div>
                    </div>
                )}
            </Card>
        </div>
    );
};

export default fup;