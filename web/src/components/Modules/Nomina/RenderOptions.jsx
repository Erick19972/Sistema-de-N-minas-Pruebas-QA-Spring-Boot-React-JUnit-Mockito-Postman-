import { useState } from "react";
import { Row, Col, Form } from "react-bootstrap";

export default function RenderOptions({
    options,
    visibleRows,
    setVisibleRows,
}) {
    return (
        <div
            className="selection-options"
            style={{ width: "20rem" }}
        >
            <p className="w-100 mb-3 text-center">
                <b>Mostrar</b>
            </p>
            <style>{`
        .selection-options {
          padding-bottom: 0;
        }
        .form-check-label {
          margin-top: 8px;
          font-size: 0.9rem;
          color: #333;
          text-align: center;
        }
      `}</style>
            <Row className="align-items-center">
                {options.map((option, idx) => (
                    <Col
                        key={idx}
                        xs={4}
                        className="d-flex flex-column align-items-center"
                    >
                        <Form.Check
                            type="radio"
                            //   id={option.id}
                            name="selection"
                            checked={
                                visibleRows ===
                                option.value
                            }
                            onChange={() =>
                                setVisibleRows(
                                    option.value
                                )
                            }
                        />
                        <span className="form-check-label">
                            {option.label}
                        </span>
                    </Col>
                ))}
            </Row>
        </div>
    );
}
