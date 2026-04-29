export default function UI_Showroom() {
  return (
    <div
      className="bg-red-500 d-flex justify-content-center align-items-center"
      style={{ width: "500px", height: "550px", position: "relative"}}
    >
      <p className="m-0 mb-3" style={{ color: "white", fontSize: "11rem" }}>
        🖥️
      </p>
      <img className="mb-5" src="favicon.png" style={{position: "absolute", width: "50px"}}/>
    </div>
  );
}
