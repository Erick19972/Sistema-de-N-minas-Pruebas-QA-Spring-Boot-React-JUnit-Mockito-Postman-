import { FaInfoCircle } from "react-icons/fa";

export default function InfoTip({ text }) {
    return (
        <div className="d-flex align-items-center gap-2 my-3">
            <FaInfoCircle className="text-primary"/>
            <p className="mb-0 fs-9">{text}</p>
        </div>
    );
}
