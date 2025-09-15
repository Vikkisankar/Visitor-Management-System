import React from "react";
import { Routes, Route, Link, Navigate } from "react-router-dom";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import Companies from "./pages/Companies";
import Visits from "./pages/Visits";
import PreRegister from "./pages/PreRegister";
import Visitors from "./pages/Visitors";
import { getCurrentUser, logout } from "./services/auth";
import VisitorReport from "./pages/VisitorReport"; // ✅ make sure this file exists

function Nav() {
  const user = getCurrentUser();
  return (
    <div className="nav">
      <Link to="/">Dashboard</Link> |{" "}
      <Link to="/companies">Companies</Link> |{" "}
      <Link to="/visits">Visits</Link> |{" "}
      <Link to="/visitors">Visitors</Link> |{" "}
      <Link to="/pre-register">Pre-Register</Link> |{" "}
      <Link to="/reports">Reports</Link>
      {user ? (
        <span style={{ float: "right" }}>
          Hello {user.name} (
          <a
            href="#"
            onClick={(e) => {
              e.preventDefault();
              logout();
              window.location = "/login";
            }}
          >
            Logout
          </a>
          )
        </span>
      ) : (
        <span style={{ float: "right" }}>
          <Link to="/login">Login</Link> | <Link to="/register">Register</Link>
        </span>
      )}
    </div>
  );
}

export default function App() {
  return (
    <div>
      <Nav />
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/pre-register" element={<PreRegister />} />
        <Route path="/companies" element={<Companies />} />
        <Route path="/visits" element={<Visits />} />
        <Route path="/visitors" element={<Visitors />} />
        <Route path="/reports" element={<VisitorReport />} /> {/* ✅ Reports route */}
        <Route path="/" element={<Dashboard />} />
        <Route path="*" element={<Navigate to="/" />} />
      </Routes>
    </div>
  );
}
