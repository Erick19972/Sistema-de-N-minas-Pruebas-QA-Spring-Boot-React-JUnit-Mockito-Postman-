import { loadHook } from "@utils/lattice-design";
import { Button } from "react-bootstrap";
import { FaPenNib } from "react-icons/fa6";
import Swal from "sweetalert2";
import PlazaService from "@services/plaza.service";

export default function AccionesDocumento({
  documento,
  setCurrentDocumento,
  setShow,
  setShowFirmar,
  setShowModalNotas,
  setNotas,
  setUsuarioRechazo,
  isFirmante,
  puedeFirmar,
  can,
}) {
  const [usuario] = loadHook("useUsuario");
  const estatusTramite = documento.estatusTramite || "";

  const handleAplicarMovimientos = async () => {
    const result = await Swal.fire({
      title: "¿Estás seguro?",
      text: "Esta acción aplicará los movimientos del documento.",
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, aplicar",
      cancelButtonText: "Cancelar",
    });

    if (result.isConfirmed) {
      Swal.fire({
        title: "Aplicando movimientos...",
        text: "Por favor, espera.",
        allowOutsideClick: false,
        didOpen: () => {
          Swal.showLoading();
        },
      });
      const payload = {
        id: documento.id,
        folio: documento.folio,
        idRegistroEmpleado: documento.idRegistroEmpleado,
        idTramiteEmpleado: documento.idTramiteEmpleado,
        rfc: documento.rfc,
      };

      try {
        const response =
          await PlazaService.aplicarMovimiento(payload);
        console.log("Payload enviado:", payload);
        console.log("Respuesta del servicio:", response);

        Swal.fire(
          "¡Éxito!",
          "Los movimientos han sido aplicados correctamente.",
          "success"
        );
      } catch (error) {
        let errorMessage =
          "No se pudo obtener el detalle del error.";
        let errorStatus = "N/A";

        if (error.response) {
          errorStatus = error.response.status;
          const errorData = error.response.data;
          errorMessage =
            errorData?.message ||
            (typeof errorData === "object"
              ? JSON.stringify(errorData)
              : errorData) ||
            "El servidor no proporcionó un mensaje de error.";
        } else if (
          error.message &&
          error.message.includes("Network Error")
        ) {
          errorStatus = "Error de Red/CORS";
          errorMessage =
            "No se pudo comunicar con el servidor. Esto puede ser un problema de CORS o de conectividad. Revisa la consola del navegador para más detalles.";
        } else {
          errorMessage = error.message;
        }

        Swal.fire({
          icon: "error",
          title: "Error al aplicar movimientos",
          html: `Se encontró un problema al intentar aplicar los movimientos.
                           <br/><br/>
                           <strong>Código de error:</strong> ${errorStatus}
                           <br/>
                           <strong>Mensaje:</strong> <pre style="text-align: left; background-color: #f3f3f3; padding: 10px; border-radius: 5px; word-wrap: break-word;">${errorMessage}</pre>`,
        });
      }
    }
  };

  return (
    <div className="acciones-documento d-flex align-items-center justify-content-end flex-wrap gap-2">
      <style>{`
                .acciones-documento .btn {
                    padding: 0.5rem 0.8rem !important;
                    font-size: 0.9rem !important;
                    min-width: 160px;
                }
            `}</style>
      <Button
        onClick={() => {
          setShow(true);
          setCurrentDocumento(documento);
        }}
        className="px-3"
        size="sm"
      >
        Detalles
      </Button>

      {documento.validado == false && (
        <Button
          onClick={() => {
            setNotas(documento.notas);
            setShowModalNotas(true);
            setUsuarioRechazo("test");
            console.log(documento);
            console.log(documento.notas);
          }}
        >
          {"Ver Motivo Rechazo"}
        </Button>
      )}

      {(isFirmante || documento.validado) &&
        documento.validado !== false && (
          <Button
            className="px-3"
            style={{
              backgroundColor: "#4F100D",
              border: "none",
            }}
            onClick={() => {
              setShowFirmar(true);
              setCurrentDocumento(documento);
              console.log(documento.firmantes);
              console.log(puedeFirmar);
            }}
          >
            {!documento.validado &&
              puedeFirmar &&
              estatusTramite == "FIRMA_ELECTRONICA" && (
                <span className="me-1">
                  <FaPenNib />
                </span>
              )}
            <span>{`Ver ${
              documento.validado ||
              !puedeFirmar ||
              estatusTramite != "FIRMA_ELECTRONICA"
                ? "Documento"
                : "y Firmar"
            }`}</span>
          </Button>
        )}
      {can("Aplicar Movimientos") &&
        documento.validado &&
        estatusTramite == "APLICAR_MOVIMIENTOS" && (
          <Button
            variant="success"
            onClick={handleAplicarMovimientos}
          >
            Aplicar Movimientos
          </Button>
        )}
    </div>
  );
}
