import React, { useState, useCallback, useRef, useEffect } from "react";
import "./customForm.css";
import { Switch } from "antd";

const CustomForm = ({
  fields,
  onSubmit,
  onChange,
  title,
  buttonText,
  extraChild,
  formData: externalFormData = {},
}) => {
  const [formErrors, setFormErrors] = useState({});
  const [isFormVisible, setIsFormVisible] = useState(false);
  const [showSuggestions, setShowSuggestions] = useState(null);
  const suggestionRef = useRef(null); // 👈 Referencia para la lista de sugerencias

  // 👇 Detecta clic fuera para ocultar sugerencias
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (
        suggestionRef.current &&
        !suggestionRef.current.contains(event.target)
      ) {
        setShowSuggestions(null);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  const handleSwitchChange = useCallback((checked) => {
    setIsFormVisible(checked);
  }, []);

  const handleSubmit = useCallback(
    (event) => {
      event.preventDefault();
      const newErrors = {};

      fields.forEach((field) => {
        const value = externalFormData[field.name] || "";
        if (field.controlledBySwitch && !isFormVisible) return;
        if (field.required && !value) {
          newErrors[field.name] = "Este campo es obligatorio.";
        }
        if (field.validate) {
          const errorMessage = field.validate(value);
          if (errorMessage !== true) {
            newErrors[field.name] = errorMessage;
          }
        }
      });

      if (Object.keys(newErrors).length > 0) {
        setFormErrors(newErrors);
        return;
      }

      setFormErrors({});
      onSubmit?.(externalFormData);
    },
    [fields, externalFormData, isFormVisible, onSubmit]
  );

  const handleInputChange = useCallback(
    (event, field) => {
      const { name, value } = event.target;
      const newValue = field.upperCase ? value.toUpperCase() : value;
      let updatedData = {};
      let updatedErrors = {};

      if (field.maxLength && newValue.length > field.maxLength) return;

      if (field.type === "curp") {
        const curp = newValue.replace(/\s/g, "").toUpperCase();
        if (curp.length > 18) return;
        updatedData = { [name]: curp };
        const curpPattern =
          /^[A-Z][AEIOU][A-Z]{2}\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])[HM](AS|BC|BS|CC|CS|CH|CL|CM|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)[B-DF-HJ-NP-TV-Z]{3}[0-9A-Z]\d$/;
        updatedErrors = !curpPattern.test(curp)
          ? { [name]: "El CURP no cumple con el formato válido." }
          : { [name]: "" };
      } else if (field.type === "nss") {
        const nss = newValue.replace(/\D/g, "");
        if (nss.length > 11) return;
        updatedData = { [name]: nss };
        updatedErrors =
          nss.length !== 11
            ? {
                [name]:
                  "El número de seguridad social debe tener exactamente 11 caracteres.",
              }
            : { [name]: "" };
      } else if (field.type === "year") {
        const year = newValue.replace(/[^0-9]/g, "");
        if (year.length > 4) return;
        updatedData = { [name]: year };
        updatedErrors =
          year && parseInt(year) < 1900
            ? { [name]: "El año debe ser 1900 o mayor." }
            : { [name]: "" };
      } else if (field.type === "tel") {
        const phone = newValue.replace(/[^0-9]/g, "");
        if (phone.length > 10) return;
        updatedData = { [name]: phone };
      } else if (field.type === "file") {
        updatedData = {
          [name]: newValue,
          archivos: event.target.files[0],
        };
      } else {
        updatedData = { [name]: newValue };
        updatedErrors = { [name]: "" };
      }

      if (onChange) {
        const newFormData = { ...externalFormData, ...updatedData };
        onChange(newFormData);
      }

      if (Object.keys(updatedErrors).length > 0) {
        setFormErrors((prevErrors) => ({ ...prevErrors, ...updatedErrors }));
      }
    },
    [onChange, externalFormData]
  );

  const handleNumberChange = useCallback(
    (event, field) => {
      const { name, value } = event.target;
      const numericValue = value.replace(/[^0-9]/g, "");
      onChange?.({ ...externalFormData, [name]: numericValue });
    },
    [onChange, externalFormData]
  );

  const handleBlur = useCallback(
    (event, field) => {
      if (field.type === "number" && event.target.value < 0) {
        onChange?.({ ...externalFormData, [event.target.name]: "0" });
      }
      // ❌ NO ocultamos sugerencias aquí
    },
    [onChange, externalFormData]
  );

  const renderField = useCallback(
    (field, index) => {
      if (field.type === "divider") {
        return (
          <div key={index} className="col-12 mt-3 mb-2">
            <h5 className="divider-title">{field.label}</h5>
          </div>
        );
      }

      if (field.controlledBySwitch && !isFormVisible) return null;

      const commonProps = {
        id: field.name,
        name: field.name,
        value: externalFormData[field.name] || "",
        onChange: (e) => handleInputChange(e, field),
        onFocus: () => field.suggestions && setShowSuggestions(field.name),
        onBlur: (e) => handleBlur(e, field),
        className: `form-control ${formErrors[field.name] ? "is-invalid" : ""}`,
        placeholder: field.placeholder || "",
        required: field.required,
        disabled: field.disabled,
        pattern: field.pattern,
        maxLength: field.maxLength,
        autoComplete: field.autoComplete || "off",
        style: field.style,
      };

      return (
        <div
          key={index}
          className={`col-12 col-md-${
            field.colSize || 6
          } mb-3 position-relative ${field.className || ""}`}
        >
          <div className="form-group">
            <label htmlFor={field.name} className="form-label">
              {field.label}
              {field.required && <span className="text-danger">*</span>}
              {field.controlledBySwitch && (
                <Switch
                  checked={isFormVisible}
                  onChange={handleSwitchChange}
                  checkedChildren="Sí"
                  unCheckedChildren="No"
                  className="mx-2"
                />
              )}
            </label>

            {field.type === "select" ? (
              <select {...commonProps}>
                <option value="">{field.placeholder || "Seleccione..."}</option>
                {field.options?.map((option, idx) => (
                  <option key={idx} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            ) : field.type === "textarea" ? (
              <textarea {...commonProps} rows={field.rows || 3}></textarea>
            ) : field.type === "date" ? (
              <input {...commonProps} type="date" />
            ) : field.type === "checkbox" ? (
              <div className="form-check">
                <input
                  type="checkbox"
                  className="form-check-input"
                  id={field.name}
                  name={field.name}
                  checked={externalFormData[field.name] || false}
                  onChange={(e) =>
                    handleInputChange(
                      {
                        target: {
                          name: field.name,
                          value: e.target.checked,
                        },
                      },
                      field
                    )
                  }
                />
                <label className="form-check-label" htmlFor={field.name}>
                  {field.checkboxLabel || field.label}
                </label>
              </div>
            ) : field.type === "number" ? (
              <input
                {...commonProps}
                type="text"
                onChange={(e) => handleNumberChange(e, field)}
              />
            ) : (
              <>
                <input {...commonProps} type="text" />
                {field.suggestions &&
                  showSuggestions === field.name &&
                  field.suggestions.length > 0 && (
                    <div
                      className="custom-suggestion-list"
                      ref={suggestionRef}
                    >
                      {field.suggestions
                        .filter((sug) =>
                          sug
                            .toLowerCase()
                            .startsWith(
                              (externalFormData[field.name] || "").toLowerCase()
                            )
                        )
                        .slice(0, 100)
                        .map((sug, idx) => (
                          <div
                            key={idx}
                            className="custom-suggestion-item"
                            onMouseDown={() => {
                              handleInputChange(
                                {
                                  target: {
                                    name: field.name,
                                    value: sug,
                                  },
                                },
                                field
                              );
                              setShowSuggestions(null);
                            }}
                          >
                            {sug}
                          </div>
                        ))}
                    </div>
                  )}
              </>
            )}

            {formErrors[field.name] && (
              <div className="invalid-feedback">{formErrors[field.name]}</div>
            )}
          </div>
        </div>
      );
    },
    [
      externalFormData,
      formErrors,
      isFormVisible,
      handleInputChange,
      handleBlur,
      handleSwitchChange,
      handleNumberChange,
      showSuggestions,
      onChange,
    ]
  );

  return (
    <form onSubmit={handleSubmit} className="form-custom">
      {title && <h5>{title}</h5>}
      <div className="container-custom-form row">{fields.map(renderField)}</div>
      <div className="d-flex justify-content-end mt-3">
        <button type="submit" className="btn btn-primary">
          {buttonText || "Guardar"}
        </button>
      </div>
      {extraChild && extraChild}
    </form>
  );
};

export default React.memo(CustomForm);
