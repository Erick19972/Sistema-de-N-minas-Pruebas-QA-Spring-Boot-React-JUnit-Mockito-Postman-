import { loadHook } from "@utils/lattice-design";
import { Button } from "react-bootstrap";

const colors = {
    Admin: [
        { title: "Admin. 2021 - 2027", value: "wine" },
    ],
    Solid: [
      { title: "Vino", value: "wine" },
      { title: "Gris", value: "gray" },
      { title: "Verde", value: "green" },
      { title: "Cián", value: "cyan" },
      { title: "Verde Azulado", value: "teal" },
      { title: "Rojo", value: "red" },
      { title: "Morado", value: "purple" },
      { title: "Rosado", value: "pink" },
      { title: "Azul", value: "blue" },
      { title: "Amarillo", value: "yellow" },
      { title: "Naranja", value: "orange" },
      { title: "Café", value: "brown" },
      { title: "Negro", value: "brand-black" },
    ],
    // Metallic: [
    //   { title: "Oro", value: "gold" },
    //   { title: "Plata", value: "silver" },
    //   { title: "Bronce", value: "bronze" },
    // ],
    Gradient: [
      { title: "Top Gun Flyover", value: "top-gun-flyover" },
      { title: "Visible Village", value: "visible-village" },
      { title: "Blue Suede Shoes", value: "blue-suede-shoes" },
      { title: "Mermaids Tale", value: "mermaids-tale" },
      { title: "Cobb", value: "cobb" },
      { title: "Felicity", value: "felicity" },
      { title: "Small House", value: "small-house" },
      { title: "Jelibon", value: "jelibon" },
      { title: "Amazon", value: "amazon" },
      { title: "Fake Plant", value: "fake-plant" },
      { title: "Hulk Smash", value: "hulk-smash" },
      { title: "Kermits Tea", value: "kermits-tea" },
      { title: "Shrek Swamp", value: "shrek-swamp" },
    ],
  };

export default function TemaUI() {
    return (
        <div className="d-flex flex-column gap-5 mb-5">
            <div>
                <h2 className="mb-4">Colores Oficiales</h2>
                <div
                    className="w-100 d-grid"
                    style={{ gridTemplateColumns: "repeat(5, 1fr)", gap: "2rem" }}
                >
                    {(colors.Admin).map((color) => {
                        return <BotonTema color={color} key={color.title}/>;
                    })}
                </div>
            </div>
            <div>
                <h2 className="mb-4">Colores Solidos</h2>
                <div
                    className="w-100 d-grid"
                    style={{ gridTemplateColumns: "repeat(5, 1fr)", gap: "2rem" }}
                >
                    {(colors.Solid).map((color) => {
                        return <BotonTema color={color} key={color.title}/>;
                    })}
                </div>
            </div>
            {/* <div>
                <h2 className="mb-4">Colores Metalicos</h2>
                <div
                    className="w-100 d-grid"
                    style={{ gridTemplateColumns: "repeat(5, 1fr)", gap: "2rem" }}
                >
                    {(colors.Metallic).map((color) => {
                        return <BotonTema color={color} key={color.title}/>;
                    })}
                </div>
            </div> */}
            <div>
                <h2 className="mb-4">Gradientes</h2>
                <div
                    className="w-100 d-grid"
                    style={{ gridTemplateColumns: "repeat(5, 1fr)", gap: "2rem" }}
                >
                    {(colors.Gradient).map((color) => {
                        return <BotonTema color={color} key={color.title}/>;
                    })}
                </div>
            </div>
        </div>
    );
}

function BotonTema({color}) {
    const [theme, setTheme] = loadHook("useTheme");

    return (
        <Button
            className={`bg-${color.value}`}
            style={{ backgroundColor: `var(--${color.value}) !important` }}
            onClick={() => {
                localStorage.setItem("theme", color.value);
                console.log("Theme set", color.value);
                setTheme(color.value);
            }}
        >
            {color.title}
        </Button>
    );
}
