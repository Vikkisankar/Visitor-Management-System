import React, { useState } from "react";
import CameraCapture from "../components/CameraCapture";

function Register() {
  const [visitor, setVisitor] = useState({
    name: "",
    email: "",
    phone: "",
    company: "",
  });
  const [photo, setPhoto] = useState(null);

  const handleChange = (e) => {
    setVisitor({ ...visitor, [e.target.name]: e.target.value });
  };

  const handleCapture = async (imageData) => {
    setPhoto(imageData);

    // Send to backend
    const res = await fetch("http://localhost:8080/api/visits/capture-photo", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ image: imageData }),
    });

    const data = await res.json();
    console.log("Photo saved:", data.photoPath);

    // attach photoPath to visitor
    setVisitor((prev) => ({ ...prev, photoPath: data.photoPath }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const res = await fetch("http://localhost:8080/api/visits", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(visitor),
    });

    if (res.ok) {
      alert("Visitor registered successfully!");
    } else {
      alert("Error registering visitor");
    }
  };

  return (
    <div>
      <h2>Register Visitor</h2>
      <form onSubmit={handleSubmit}>
        <input name="name" placeholder="Name" onChange={handleChange} />
        <input name="email" placeholder="Email" onChange={handleChange} />
        <input name="phone" placeholder="Phone" onChange={handleChange} />
        <input name="company" placeholder="Company" onChange={handleChange} />

        <h3>Capture Photo</h3>
        <CameraCapture onCapture={handleCapture} />
        {photo && <img src={photo} alt="Captured" width="150" />}

        <br />
        <button type="submit">Submit</button>
      </form>
    </div>
  );
}

export default Register;
