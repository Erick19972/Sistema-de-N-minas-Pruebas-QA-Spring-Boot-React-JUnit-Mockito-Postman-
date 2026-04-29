import { IconButton } from "@mui/material";
import { IoArrowBackCircleOutline } from "react-icons/io5";
import { CSSTransition } from "react-transition-group";
import "./card.css";
import { Badge } from "react-bootstrap";
import { AiOutlineClose } from "react-icons/ai";

const Card = (props) => {
    return (
        <div
            className={`main-card ${props.className || ""}`}
            id={props.id}
        >
            <div
                className={`card-header ${
                    props.close
                        ? "w-100 justify-content-between align-items-center"
                        : ""
                }`}
            >
                {props.back && (
                    <IconButton
                        type="link"
                        className="button-options"
                        onClick={props.back}
                    >
                        <IoArrowBackCircleOutline
                            style={{
                                fontSize: "35px",
                                color: "#000000",
                            }}
                        />
                    </IconButton>
                )}
                <h3
                    style={{ fontSize: "1.15rem" }}
                    className="mx-2"
                >
                    {props.title}
                </h3>
                {props.close && (
                    <AiOutlineClose
                        onClick={props.onClose}
                        className="text-muted mx-2 hover-pointer"
                        style={{
                            fontSize: "1.3rem",
                        }}
                    />
                )}
                {props.btn && (
                    <button
                        className="btn btn-custom-primary"
                        onClick={props.btnFunction}
                    >
                        Crear usuario
                    </button>
                )}
            </div>

            <div className="card-body">
                {props.children}
            </div>
        </div>
    );
};

export default Card;
