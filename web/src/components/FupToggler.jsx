import FormatoUnicoDePersonalEstatal from "../components/Modules/administracion-plazas/formato-unico-de-personal-estatal/FormatoUnicoDePersonalEstatal";
import  FUP  from "./FUP";

export default function FupToggler() {
  return (
    <div className="d-flex flex-column gap-4">
      {/* <div className="w-25 d-flex justify-contente-between">
        <button>Legacy</button>
        <button>New</button>
      </div> */}
      <FUP/>
      <FormatoUnicoDePersonalEstatal />
    </div>
  );
}
