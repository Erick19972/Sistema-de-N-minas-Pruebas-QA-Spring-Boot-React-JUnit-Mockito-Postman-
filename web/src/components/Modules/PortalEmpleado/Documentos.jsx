import FileCard from "@common/FileCard";
import { axiosInstance } from "@utils/axios.config";
import { loadHook } from "@utils/lattice-design";
import { useEffect, useState } from "react";
import "@assets/css/DocumentosGrid.css";

const allDocumentosURL = `/recursos_humanos/documentos/empleado`;

const documentoURL = `/recursos_humanos/documentos`;

export default function Documentos({ empleado }) {
  const [usuario] = loadHook("useUsuario");
  const [documentos, setDocumentos] = useState(null);

  useEffect(() => {
    if (empleado) {
      axiosInstance
        .get(`recursos_humanos/documentos/empleado/${empleado.idEmpleado}`)
        .then((allDocsResp) => {
          console.log(allDocsResp.data);
          setDocumentos(allDocsResp.data);
        });
    }
  }, [empleado]);

  return (
    <div
      className="d-grid gap-4 w-100 documentos-grid"
      // style={{ gridTemplateColumns: "1fr 1fr" }}
    >
      {documentos &&
        documentos.map((doc) => {
          doc.fileURL = `${documentoURL}/${doc.id}`;
          return (
            <FileCard
              key={doc.id}
              file={doc}
              documentType={`Tipo de Doc: ${doc.tipoDocumentoId}`}
              // replaceLabel="Editar"
              withoutReplaceButton={true}
              withoutRejectButton={true}
              // withoutButtons={false}
              preview={true}
              // onReplace={() => handleEditData()}
              // onDelete={async () => fetchOrden()}
              // onValidate={async () => fetchOrden()}
              // onReject={() => handleReject()}
            />
          );
        })}
    </div>
  );
}
