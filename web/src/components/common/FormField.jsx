import React from "react";
import { Form, Row } from "react-bootstrap";

/**
 * FormField
 *
 * Componente reutilizable para renderizar distintos tipos de campos de formulario.
 *
 * @param {string} label - Etiqueta que se mostrará arriba del campo.
 * @param {string} name - Nombre del campo, usado para identificarlo y vincularlo con el estado.
 * @param {string} type - Tipo de input. Soporta: "text", "number", "textarea", "select", "checkbox", "checkbox-multiple", "radio".
 * @param {string} [placeholder] - Texto placeholder dentro del input.
 * @param {*} value - Valor actual del campo.
 * @param {Array<{ label: string, value: string|number }>} [options=[]] - Opciones para los tipos "select", "radio" y "checkbox-multiple".
 * @param {number} [minLength] - Longitud mínima permitida (para inputs de texto).
 * @param {number} [maxLength] - Longitud máxima permitida.
 * @param {number} [min] - Valor mínimo permitido (para inputs numéricos).
 * @param {number} [max] - Valor máximo permitido.
 * @param {string} [allowedChars] - Tipo de caracteres permitidos: "alfanumerico", "numerico", "alfanumericoConEspacios".
 * @param {boolean} [disabled=false] - Si el campo está deshabilitado.
 * @param {function} onChange - Función que se ejecuta cuando el valor cambia. Recibe un objeto tipo `{ target: { name, value } }`.
 * @param {function} [onBlur] - Función que se ejecuta cuando el campo pierde el foco.
 * @param {string} [className] - Clase CSS adicional para el grupo del formulario.
 * @param {string} [list] - ID de una lista `datalist` externa (solo para inputs de texto).
 * @param {string} [errorMessage] - Mensaje de error a mostrar si `showErrorMessage` es `true`.
 * @param {boolean} [showErrorMessage=false] - Si se debe mostrar el mensaje de error.
 * @param {object} [styleInput={}] - Estilos adicionales en línea para el campo de entrada.
 * @param {number} [rows] - Número de filas para el textarea.
 * @param {string[]} [suggestions=[]] - Lista de sugerencias que se muestran en un datalist.
 **/

const FormField = ({
  label,
  name,
  type,
  placeholder,
  value,
  customRadioValue,
  options = [],
  minLength,
  maxLength,
  min,
  max,
  allowedChars,
  disabled = false,
  required = false,
  onChange,
  onBlur,
  className,
  classContent,
  list,
  errorMessage,
  showErrorMessage = false,
  styleInput = {},
  rows,
  suggestions = [],
}) => {
  const handleChange = (e) => {
    let inputValue;

    if (type === "checkbox") {
      inputValue = e.target.checked;
    } else if (type === "checkbox-multiple") {
      const optionValue = e.target.value;
      const checked = e.target.checked;
      const currentArray = Array.isArray(value) ? value : [];
      inputValue = checked
        ? [...currentArray, optionValue]
        : currentArray.filter((v) => v !== optionValue);
    } else if (type === "radio") {
      inputValue = e.target.value;
    } else {
      let val = e.target.value;
      if (type === "text" || type === "textarea") {
        val = val.toUpperCase();
      }
      switch (allowedChars) {
        case "alfanumerico":
          val = val.replace(/[^\p{L}\p{N}]/gu, "");
          break;
        case "numerico":
          val = val.replace(/[^\p{N}]/gu, "");
          break;
        case "alfanumericoConEspacios":
          val = val.replace(/[^\p{L}\p{N}\s]/gu, "");
          break;
        default:
          break;
      }
      inputValue = val;
    }

    onChange({ target: { name, value: inputValue } });
  };

  const defaultInputStyle = {
    width: "100%",
    maxWidth: "100%",
    minHeight: type === "textarea" ? "100px" : "40px",
    borderWidth: "1px",
    borderRadius: "4px",
    borderColor: "#ccc",
    color: disabled ? "gray" : "black",
    ...styleInput,
  };

  const datalistId = `datalist-${name}`;

  return (
    <Form.Group className={`${classContent} mb-3`}>
      {type !== "checkbox" &&
        type !== "radio" &&
        type !== "checkbox-multiple" &&
        label && (
          <Form.Label className="fw-bold" style={{ color: "black" }}>
            {label}:
          </Form.Label>
        )}

      {type === "select" ? (
        <Form.Control
          as="select"
          name={name}
          value={value}
          disabled={disabled}
          onChange={handleChange}
          onBlur={onBlur}
          className={className}
          style={{
            ...defaultInputStyle,
            overflowY: "auto",
            height: "auto",
            maxHeight: "150px",
          }}
          size={5}
        >
          <option value="" disabled={required ? true : false}>
            Seleccione una opción
          </option>
          {options.map((option, index) => (
            <option key={index} value={option.value}>
              {option.label}
            </option>
          ))}
        </Form.Control>
      ) : type === "checkbox" ? (
        <Form.Check
          type="checkbox"
          name={name}
          label={label}
          checked={!!value}
          disabled={disabled}
          onChange={handleChange}
          onBlur={onBlur}
          className={className}
        />
      ) : type === "textarea" ? (
        <Form.Control
          as="textarea"
          name={name}
          placeholder={placeholder}
          value={value}
          rows={rows || 5}
          disabled={disabled}
          onChange={handleChange}
          onBlur={onBlur}
          style={defaultInputStyle}
          className={className} // ← ✅ Aquí se aplica correctamente
        />
      ) : type === "radio" || type === "checkbox-multiple" ? (
        <>
          <Form.Label className="fw-bold d-block" style={{ color: "black" }}>
            {label}
          </Form.Label>
          <Row>
            {options.map((option, index) => (
              <div
                className="col-lg-3 col-12 mb-3 d-flex align-items-center"
                key={index}
              >
                <Form.Check
                  type={type === "radio" ? "radio" : "checkbox"}
                  name={name}
                  id={`${name}-${option.value || "otro"}`}
                  label={option.label}
                  value={option.value}
                  checked={
                    type === "radio"
                      ? option.value === ""
                        ? value !== "" &&
                          !options.some((opt) => opt.value === value)
                        : value === option.value
                      : Array.isArray(value) && value.includes(option.value)
                  }
                  disabled={disabled}
                  onChange={handleChange}
                  onBlur={onBlur}
                  className={className}
                />
                {type === "radio" && option.value === "empty" && (
                  <Form.Control
                    type="text"
                    size="sm"
                    className="ms-auto"
                    style={{ maxWidth: "100px" }}
                    placeholder="Especifique"
                    value={customRadioValue || ""}
                    name={name}
                    disabled={disabled}
                    onChange={(e) =>
                      onChange({
                        target: {
                          name: `${name}Value`,
                          value: e.target.value,
                        },
                      })
                    }
                    onBlur={onBlur}
                  />
                )}
              </div>
            ))}
          </Row>
        </>
      ) : (
        <>
          <Form.Control
            type={type}
            name={name}
            placeholder={placeholder}
            value={value}
            maxLength={maxLength}
            minLength={minLength}
            max={max}
            min={min}
            disabled={disabled}
            onChange={handleChange}
            onBlur={onBlur}
            list={suggestions.length > 0 ? datalistId : list}
            autoComplete="off"
            style={defaultInputStyle}
            className={className}
          />
          {suggestions.length > 0 && (
            <datalist id={datalistId}>
              {suggestions.map((suggestion, index) => (
                <option key={index} value={suggestion} />
              ))}
            </datalist>
          )}
        </>
      )}

      {showErrorMessage && <span className="text-danger">{errorMessage}</span>}
    </Form.Group>
  );
};

export default FormField;
