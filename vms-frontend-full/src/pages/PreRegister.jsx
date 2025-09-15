import React, { useState, useEffect } from "react";
import CameraCapture from "../components/CameraCapture";
import API from "../services/api";

export default function PreRegister() {
  const [companies, setCompanies] = useState([]);
  const [form, setForm] = useState({
    visitorName: "",
    visitorEmail: "",
    visitorPhone: "",
    idProofType: "",
    idProofNumber: "",
    companyId: "",
    visitingPerson: "",
    type: "NORMAL",
  });
  const [photo, setPhoto] = useState(null);
  const [info, setInfo] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    API.get("/companies").then((r) => setCompanies(r.data));
  }, []);

  const validateForm = () => {
    if (!form.visitorName) return "Name is required";
    if (!form.visitorEmail) return "Email is required";
    if (!form.visitorPhone) return "Phone is required";
    if (!form.idProofType) return "ID Proof Type is required";
    if (!form.idProofNumber) return "ID Proof Number is required";
    if (!form.companyId) return "Company selection is required";
    if (!form.visitingPerson) return "Visiting Person is required";
    if (!form.type) return "Visitor type is required";
    if (!photo) return "Visitor photo is required";
    return null;
  };

  const submit = async (e) => {
    e.preventDefault();
    const validationError = validateForm();
    if (validationError) {
      setError(validationError);
      return;
    }
    setError("");

    const fd = new FormData();
    fd.append(
      "payload",
      new Blob([JSON.stringify(form)], { type: "application/json" })
    );
    fd.append("photo", photo);

    try {
      const { data } = await API.post("/public/pre-register", fd, {
        headers: { "Content-Type": "multipart/form-data" },
      });
      setInfo(data);
      alert("Pre-registered successfully!");
    } catch (err) {
      console.error("Submit failed:", err);
      setError("Error while submitting form. Check console.");
    }
  };

  return (
    <div className="card" style={{ maxWidth: 700, padding: 20 }}>
      <h3>Visitor Pre-Registration</h3>

      <form onSubmit={submit}>
        <input
          placeholder="Name"
          value={form.visitorName}
          onChange={(e) => setForm((f) => ({ ...f, visitorName: e.target.value }))}
        />
        <input
          placeholder="Email"
          type="email"
          value={form.visitorEmail}
          onChange={(e) => setForm((f) => ({ ...f, visitorEmail: e.target.value }))}
        />
        <input
          placeholder="Phone"
          type="tel"
          value={form.visitorPhone}
          onChange={(e) => setForm((f) => ({ ...f, visitorPhone: e.target.value }))}
        />

        {/* ID Proof Dropdown */}
        <select
          value={form.idProofType}
          onChange={(e) => setForm((f) => ({ ...f, idProofType: e.target.value }))}
        >
          <option value="">Select ID Proof Type</option>
          <option value="AADHAR">Aadhar</option>
          <option value="PAN">PAN</option>
          <option value="VOTER_ID">Voter ID</option>
          <option value="PASSPORT">Passport</option>
          <option value="DRIVING_LICENSE">Driving License</option>
        </select>

        <input
          placeholder="ID Proof Number"
          value={form.idProofNumber}
          onChange={(e) => setForm((f) => ({ ...f, idProofNumber: e.target.value }))}
        />

        {/* Company Dropdown */}
        <select
          value={form.companyId}
          onChange={(e) => setForm((f) => ({ ...f, companyId: Number(e.target.value) }))}
        >
          <option value="">Select Company</option>
          {companies.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>

        <input
          placeholder="Visiting Person (email)"
          value={form.visitingPerson}
          onChange={(e) => setForm((f) => ({ ...f, visitingPerson: e.target.value }))}
        />

        {/* Visitor Type Dropdown */}
        <select
          value={form.type}
          onChange={(e) => setForm((f) => ({ ...f, type: e.target.value }))}
        >
          {["CONTRACTOR", "VENDOR", "VIP", "DELEGATE", "NORMAL"].map((t) => (
            <option key={t} value={t}>
              {t}
            </option>
          ))}
        </select>

        {/* Camera Capture */}
        <label>Photo:</label>
        <CameraCapture onCapture={(file) => setPhoto(file)} />

        {error && <p style={{ color: "red" }}>{error}</p>}

        <br />
        <button type="submit">Submit</button>
      </form>

      {info && (
        <div className="card" style={{ marginTop: 12, padding: 10 }}>
          <b>Submitted!</b>
          <div>Visit ID: {info.visitId}</div>
          <div>Pass Code: {info.passCode}</div>
        </div>
      )}
    </div>
  );
}
