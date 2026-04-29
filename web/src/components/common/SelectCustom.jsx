import { Form } from "react-bootstrap";

const formLabelStyle = {
    fontSize: "0.9rem",
    fontWeight: 700,
};

export default function SelectCustom({
    title,
    options,
    value,
    setValue,
}) {
    return (
        <div className="d-flex flex-column align-items-start">
            <p
                className="mb-2"
                style={{ ...formLabelStyle }}
            >
                {title}
            </p>
            <Form.Select
                onChange={setValue}
                value={value}
                style={{ width: "10rem" }}
            >
                {options.map((opt, idx) => {
                    return (
                        <option
                            key={idx}
                            value={opt.value}
                        >
                            {opt.label}
                        </option>
                    );
                })}
            </Form.Select>
        </div>
    );
}
