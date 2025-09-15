import React, { useState, useEffect } from "react"
import API from "../services/api"

export default function VisitorReport() {
  const [companies, setCompanies] = useState([])
  const [filters, setFilters] = useState({
    start: "",
    end: "",
    companyId: "",
    type: ""
  })
  const [visits, setVisits] = useState([])

  // ✅ Load companies for dropdown
  useEffect(() => {
    API.get("/companies").then((res) => setCompanies(res.data))
  }, [])

  // ✅ Fetch visits with filters
  const fetchReport = async () => {
    try {
      const { data } = await API.get("/visits/report", { params: filters })
      setVisits(data)
    } catch (err) {
      console.error("Error fetching report:", err)
      alert("Failed to fetch report")
    }
  }

  // ✅ Download PDF report
  const downloadPdf = async () => {
    try {
      const res = await API.get("/visits/report/pdf", {
        params: filters,
        responseType: "blob", // important for binary
      })
      const url = window.URL.createObjectURL(new Blob([res.data]))
      const link = document.createElement("a")
      link.href = url
      link.setAttribute("download", "visitor-report.pdf")
      document.body.appendChild(link)
      link.click()
      link.remove()
    } catch (err) {
      console.error("Error downloading PDF:", err)
      alert("Failed to download PDF")
    }
  }

  return (
    <div className="card" style={{ maxWidth: 1000, margin: "0 auto" }}>
      <h3>Visitor Reports</h3>

      {/* ✅ Filters */}
      <div style={{ marginBottom: 16 }}>
        <label>
          Start Date:{" "}
          <input
            type="date"
            value={filters.start}
            onChange={(e) => setFilters({ ...filters, start: e.target.value })}
          />
        </label>{" "}
        <label>
          End Date:{" "}
          <input
            type="date"
            value={filters.end}
            onChange={(e) => setFilters({ ...filters, end: e.target.value })}
          />
        </label>{" "}
        <label>
          Company:{" "}
          <select
            value={filters.companyId}
            onChange={(e) =>
              setFilters({ ...filters, companyId: e.target.value })
            }
          >
            <option value="">All</option>
            {companies.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </label>{" "}
        <label>
          Type:{" "}
          <select
            value={filters.type}
            onChange={(e) => setFilters({ ...filters, type: e.target.value })}
          >
            <option value="">All</option>
            <option value="NORMAL">NORMAL</option>
            <option value="VIP">VIP</option>
            <option value="CONTRACTOR">CONTRACTOR</option>
            <option value="VENDOR">VENDOR</option>
            <option value="DELEGATE">DELEGATE</option>
          </select>
        </label>{" "}
        <button onClick={fetchReport}>Search</button>{" "}
        <button onClick={downloadPdf}>Download PDF</button>
      </div>

      {/* ✅ Results */}
      <table border="1" cellPadding="5" style={{ width: "100%" }}>
        <thead>
          <tr>
            <th>ID</th>
            <th>Visitor</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Company</th>
            <th>Type</th>
            <th>Status</th>
            <th>Check-In</th>
            <th>Check-Out</th>
          </tr>
        </thead>
        <tbody>
          {visits.length === 0 ? (
            <tr>
              <td colSpan="9" style={{ textAlign: "center" }}>
                No records found
              </td>
            </tr>
          ) : (
            visits.map((v) => (
              <tr key={v.id}>
                <td>{v.id}</td>
                <td>{v.visitor?.name}</td>
                <td>{v.visitor?.email}</td>
                <td>{v.visitor?.phone}</td>
                <td>{v.visitingCompany?.name}</td>
                <td>{v.type}</td>
                <td>{v.status}</td>
                <td>{v.checkInAt || "-"}</td>
                <td>{v.checkOutAt || "-"}</td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  )
}
