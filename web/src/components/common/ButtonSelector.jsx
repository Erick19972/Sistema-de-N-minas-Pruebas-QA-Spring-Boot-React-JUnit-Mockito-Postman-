import React from "react";
import { Button } from "react-bootstrap";

/**
 * ButtonSelector
 *
 * Componente que renderiza botones selectores, actuando como radio buttons o checkboxes.
 *
 * @param {Array<{ label: string, value: string|number }>} options - Opciones a mostrar como botones.
 * @param {string | number | Array<string|number>} value - Valor seleccionado(s).
 * @param {function} onChange - Función a ejecutar cuando cambia la selección.
 * @param {boolean} [multiple=false] - Si permite selección múltiple.
 * @param {string} [className] - Clase adicional para el contenedor.
 */

const ButtonSelector = ({
  options = [],
  value,
  onChange,
  allowDeselect = true,
  multiple = false,
  className = "",
}) => {
  const isSelected = (val) => {
    if (multiple && Array.isArray(value)) {
      return value.includes(val);
    }
    return value === val;
  };

  const handleClick = (val) => {
    if (multiple) {
      const newValue = Array.isArray(value)
        ? value.includes(val)
          ? value.filter((v) => v !== val)
          : [...value, val]
        : [val];
      onChange(newValue);
    } else {
       const isSameValue = val === value;
       if (isSameValue && !allowDeselect) {
        return;
      }
      onChange(val === value ? null : val); // permite deseleccionar
    }
  };

  return (
    <div
      className={`d-flex justify-content-center align-items-center flex-wrap gap-4 mb-3 mt-2 ${className}`}
    >
      {options.map((option, index) => (
        <button
          key={index}
          className={`btn ${
            isSelected(option.value) ? "btn-selector" : "btn-selector-outline"
          }`}
          onClick={() => handleClick(option.value)}
        >
          {option.label}
        </button>
      ))}
    </div>
  );
};

export default ButtonSelector;
