import React, { useState } from "react";
import "./form.css";

const Form = (props) => {
  const data = props.data || {};

  return (
    <>
      <form action="">
        <div className="row">
          <div className="col-sm-12 col-md-6 mb-3">
            <label className="d-block" htmlFor="">
              Nombre<span>*</span>
            </label>
            <input
              type="text"
              className="d-block w-100"
              placeholder="Ingresa el nombre"
              defaultValue={data.nombre || ""}
            />
          </div>
          <div className="col-sm-12 col-md-6 mb-3">
            <label className="d-block" htmlFor="">
              Primer Apellido<span>*</span>
            </label>
            <input
              type="text"
              className="d-block w-100"
              placeholder="Ingresa el primer apellido"
              defaultValue={data.PrimerApellido || ""}
            />
          </div>
          <div className="col-sm-12 col-md-6 mb-3">
            <label className="d-block" htmlFor="">
              Segundo Apellido<span>*</span>
            </label>
            <input
              type="text"
              className="d-block w-100"
              placeholder="Ingresa el segundo apellido"
              defaultValue={data.SegundoApellido || ""}
            />
          </div>
          <div className="col-sm-12 col-md-6 mb-3">
            <label className="d-block" htmlFor="">
              Email<span>*</span>
            </label>
            <input
              type="email"
              className="d-block w-100"
              placeholder="Ingresa el email"
              defaultValue={data.email || ""}
            />
          </div>
          <div className="col-sm-12 col-md-6 mb-3">
            <label className="d-block" htmlFor="">
              RFC<span>*</span>
            </label>
            <input
              type="text"
              className="d-block w-100"
              placeholder="Ingresa el RFC"
              defaultValue={data.rfc || ""}
            />
          </div>
          <div className="col-sm-12 col-md-6 mb-3"></div>
        </div>
        <div className="d-flex justify-content-end">
          <button className="btn btn-custom-primary">{props.actionText}</button>
        </div>
      </form>
      <style jsx>
        {`
          .card-body label {
            color: #595959;
            font-size: 16px;
            font-weight: 600;
          }

          .card-body label span {
            color: red;
          }

          .card-body input,
          .card-body select {
            height: 56px;
            border-radius: 10px;
            border: solid 0.5px #a6a6a6;
            color: #595959;
            padding: 15px;
            background-color: white;
          }
        `}
      </style>
    </>
  );
};

export default Form;
