import { Card as BSCard, Button } from "react-bootstrap";
import { FaTrashAlt, FaEdit } from "react-icons/fa";
import ImagenesService from "@services/imagenesSistema.service";
import Swal from "sweetalert2";

const Imagecard = ({ imageData, handleShow, setRollo, refresh, alto, ancho }) => {
  
  const handleDelete = async (id) => {
    Swal.fire({
      title: '¿Estás seguro?',
      text: "¡No podrás revertir esta acción!",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#3085d6',
      cancelButtonColor: '#d33',
      confirmButtonText: 'Sí, ¡eliminar!',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        ImagenesService.deleteImagenSistema(id)
          .then((response) => {
            Swal.fire(
              '¡Eliminado!',
              response.data.mensaje || 'El registro ha sido eliminado.',
              'success'
            );
            if (refresh) {
              refresh();
            }
          })
          .catch((err) => {
            console.error(err);
            Swal.fire('Error', 'No se pudo eliminar el registro.', 'error');
          });
      }
    });
  };

  const handleEditClick = () => {
    setRollo(imageData);
    handleShow("Editar Imagen");
  };

  return (
    <BSCard 
      className="brand-shadow-50 d-flex flex-column h-100"
    >
      <div 
        style={{ 
          height: '200px', 
          width:  '100%',  
          maxWidth: '100%', 
          margin: '0 auto', 
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          backgroundColor: '#f8f9fa',
          borderBottom: "1px solid #dee2e6",
          overflow: 'hidden'
        }}
      >
        <BSCard.Img
          variant="top"
          src={imageData.src}
          style={{
            objectFit: 'contain',
            maxHeight: '100%',   
            maxWidth: '100%',
            width: 'auto',
            height: 'auto'
          }}
        />
      </div>
      <BSCard.Body className="d-flex flex-column flex-grow-1">
        <BSCard.Title>{imageData.titulo || imageData.title}</BSCard.Title>
        <BSCard.Text className="flex-grow-1">{imageData.descripcion || imageData.description}</BSCard.Text>
        
        <div className="d-flex flex-wrap justify-content-end gap-2 mt-auto">
          <Button variant="outline-danger" className="px-3" onClick={() => handleDelete(imageData.id)} title="Eliminar">
            <FaTrashAlt />
          </Button>
          <Button variant="outline-primary" onClick={handleEditClick} title="Editar">
            <FaEdit /> <span className="ms-1">Editar</span>
          </Button>
        </div>
      </BSCard.Body>
    </BSCard>
  );
};

export default Imagecard;
