import { useEffect, useRef, useState } from "react";

const DraggableModal = ({ isOpen, onClose, title, children }) => {
  const [isDragging, setIsDragging] = useState(false);
  const [position, setPosition] = useState({ x: 100, y: 100 });
  const modalRef = useRef(null);
  const [offset, setOffset] = useState({ x: 0, y: 0 });

  useEffect(() => {
    if (!isDragging) {
      return;
    }

    const handleMouseMove = (e) => {
      e.preventDefault();
      setPosition({
        x: e.clientX - offset.x,
        y: e.clientY - offset.y,
      });
    };

    const handleMouseUp = () => {
      setIsDragging(false);
    };

    document.addEventListener("mousemove", handleMouseMove);
    document.addEventListener("mouseup", handleMouseUp);

    return () => {
      document.removeEventListener("mousemove", handleMouseMove);
      document.removeEventListener("mouseup", handleMouseUp);
    };
  }, [isDragging, offset]);

  const handleMouseDown = (e) => {
    e.preventDefault();

    const modalRect = modalRef.current.getBoundingClientRect();

    setOffset({
      x: e.clientX - modalRect.left,
      y: e.clientY - modalRect.top,
    });

    setIsDragging(true);
  };

  if (!isOpen) {
    return null;
  }

  return (
    <div
      ref={modalRef}
      className="main-card position-fixed border-2"
      style={{
        top: `${position.y}px`,
        left: `${position.x}px`,
        width: "80%",
        zIndex: 1050,
        userSelect: "none",
        boxShadow: "0px 0px 10px rgba(0,0,0,0.5)"
      }}
    >
      <div
        className="card-header d-flex justify-content-between align-items-center"
        onMouseDown={handleMouseDown}
        style={{ cursor: isDragging ? "grabbing" : "grab" }}
      >
        <h5 className="card-title text-black m-0">{title}</h5>
        <button
          type="button"
          className="btn-close"
          aria-label="Close"
          onClick={onClose}
        ></button>
      </div>

      <div className="card-body">{children}</div>
    </div>
  );
};

export default DraggableModal;
