import React from "react";
import { Button, Form } from "react-bootstrap";
import FormField from "@common/FormField";
import ButtonSelector from "@common/ButtonSelector";
import CodeEditor from "../../../ui/CodeEditor";
import Swal from "sweetalert2";
import { FaInfoCircle } from "react-icons/fa";

const FormularioPensionAlimenticia = ({
  beneficiario,
  handleBeneficiarioChange,
  desde,
  hasta,
  tipoCalculo,
  monto,
  handleChange,
}) => {
  const mostrarAlertaInfo = () => {
    Swal.fire({
      title: 'Información',
      html: `
        Para registrar a otro beneficiario, es necesario crear 
        una <strong>nueva incidencia</strong> (un nuevo oficio) 
        con el concepto 60.
      `,
      icon: 'info',
      confirmButtonText: 'Entendido'
    });
  }
  return (
    <div className="col-12 mt-4">
      <div className="border rounded p-3 mb-4 position-relative shadow-sm">
        <h5 className="mb-3 fw-bold text-primary d-flex align-items-center">
          Datos del Beneficiario
          <FaInfoCircle
            className="ms-2 text-info"
            style={{ cursor: 'pointer', fontSize: '0.9rem' }}
            onClick={mostrarAlertaInfo} 
            title="Más información"
          />
        </h5>
        <div className="row">
          <FormField
            label="RFC Beneficiario"
            name="rfc_beneficiario"
            type="text"
            value={beneficiario.rfc_beneficiario}
            onChange={handleBeneficiarioChange}
            classContent="col-12 col-md-4 mb-3"
            required
          />
          <FormField
            label="Banco"
            name="banco"
            type="text"
            value={beneficiario.banco}
            onChange={handleBeneficiarioChange}
            classContent="col-12 col-md-4 mb-3"
            required
          />
          <FormField
            label="Número de Cuenta"
            name="numeroCuenta"
            type="number"
            value={beneficiario.numeroCuenta}
            onChange={handleBeneficiarioChange}
            classContent="col-12 col-md-4 mb-3"
            required
          />
          {/* <FormField
              label="Importe"
              placeholder="Importe a pagar"
              name="importe"
              type="number"
              value={beneficiario.importe}
              onChange={(e) => handleBeneficiarioChange(index, e)}
              classContent="col-12 col-md-4 mb-3"
              required
            /> */}
          <FormField
            label="Quincena Inicio"
            placeholder="YYYYQQ"
            name="desde"
            type="text"
            maxLength={6}
            value={desde}
            onChange={handleChange}
            classContent="col-12 col-md-6 mb-3"
            required
          />
          <FormField
            label="Quincena Fin"
            placeholder="YYYYQQ"
            name="hasta"
            type="text"
            maxLength={6}
            value={hasta}
            onChange={handleChange}
            classContent="col-12 col-md-6 mb-3"
          />
        </div>

        <hr className="my-3" />

        <div className="row align-items-end">
          <div className="col-12 col-md-5 mb-3">
            <h6 className="mb-3">Tipo Cálculo</h6>
            <ButtonSelector
              allowDeselect={false}
              options={[
                { label: "MONTO", value: 1 },
                { label: "FÓRMULA", value: 2 },
              ]}
              name="tipo_calculo"
              value={tipoCalculo}
              onChange={(val) =>
                handleChange({
                  target: { name: "tipo_calculo", value: val },
                })
              }
              required
            />
          </div>
         {tipoCalculo === 1 && (
            <div className="col-12 col-md-7 mb-3">
              <FormField
                label="Monto"
                name="monto"
                type="number"
                value={monto}
                onChange={handleChange}
                required
              />
            </div>
          )}
        </div>
        {tipoCalculo === 2 && (
          <div className="row g-3 mb-3 border-top pt-3 mt-3">
            <div className="col-md-9">
              <label className="form-label fw-bold mb-2">
                Fórmula del Beneficiario
              </label>
              <CodeEditor
                value={beneficiario.formula}
                height="30vh" 
                readOnly={false}
                onChange={(value) =>
                  handleBeneficiarioChange({
                    target: { name: "formula", value: value },
                  })
                }
              />
            </div>
            <div className="col-md-3 d-flex flex-column gap-3">
              <FormField
                label="Tipo Regla"
                name="tipoRegla"
                type="select"
                options={[
                  { label: "SPEL", value: "SPEL" },
                  { label: "DROOLS", value: "DROOLS" },
                ]}
                value={beneficiario.tipoRegla}
                onChange={handleBeneficiarioChange}
                required
              />
              <FormField
                label="Descripción Fórmula"
                name="formulaDescription"
                type="textarea"
                rows={4} 
                value={beneficiario.formulaDescription}
                onChange={handleBeneficiarioChange}
                required
              />
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default FormularioPensionAlimenticia;
