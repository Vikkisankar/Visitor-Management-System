import React, { useEffect, useState } from 'react'
import API from '../services/api'

export default function Visits() {
  const [companies, setCompanies] = useState([])
  const [visits, setVisits] = useState([])
  const [form, setForm] = useState({
    visitorName: '',
    visitorEmail: '',
    visitorPhone: '',
    idProofType: '',
    idProofNumber: '',
    companyId: '',
    visitingPerson: '',
    type: 'NORMAL'
  })
  const [photo, setPhoto] = useState(null)

  useEffect(() => {
    (async () => {
      setCompanies((await API.get('/companies')).data)
      setVisits((await API.get('/visits')).data)
    })()
  }, [])

  const submit = async (e) => {
    e.preventDefault()
    const fd = new FormData()
    fd.append('payload', new Blob([JSON.stringify(form)], { type: 'application/json' }))
    if (photo) fd.append('photo', photo)
    await API.post('/visits', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    setVisits((await API.get('/visits')).data)
  }

  const approve = async (id) => {
    await API.post(`/visits/${id}/approve`)
    setVisits((await API.get('/visits')).data)
  }

  const checkin = async (id) => {
    await API.post(`/visits/${id}/checkin`)
    setVisits((await API.get('/visits')).data)
  }

  const checkout = async (id) => {
    await API.post(`/visits/${id}/checkout`)
    setVisits((await API.get('/visits')).data)
  }

  // 👉 Download visitor pass
  const downloadPass = async (id) => {
    try {
      const res = await API.get(`/visits/${id}/pass`, { responseType: 'blob' })
      const url = window.URL.createObjectURL(new Blob([res.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `visitor-pass-${id}.pdf`)
      document.body.appendChild(link)
      link.click()
      link.remove()
    } catch (err) {
      console.error('Error downloading pass:', err)
    }
  }

  return (
    <div>
      <div className="card">
        <h3>Create Visit</h3>
        <form onSubmit={submit}>
          <input placeholder="Visitor Name" value={form.visitorName}
            onChange={e => setForm(f => ({ ...f, visitorName: e.target.value }))} />
          <input placeholder="Visitor Email" value={form.visitorEmail}
            onChange={e => setForm(f => ({ ...f, visitorEmail: e.target.value }))} />
          <input placeholder="Visitor Phone" value={form.visitorPhone}
            onChange={e => setForm(f => ({ ...f, visitorPhone: e.target.value }))} />
          <input placeholder="ID Proof Type" value={form.idProofType}
            onChange={e => setForm(f => ({ ...f, idProofType: e.target.value }))} />
          <input placeholder="ID Proof Number" value={form.idProofNumber}
            onChange={e => setForm(f => ({ ...f, idProofNumber: e.target.value }))} />
          <select value={form.companyId}
            onChange={e => setForm(f => ({ ...f, companyId: Number(e.target.value) }))}>
            <option value="">Select Company</option>
            {companies.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <input placeholder="Visiting Person (email)" value={form.visitingPerson}
            onChange={e => setForm(f => ({ ...f, visitingPerson: e.target.value }))} />
          <select value={form.type}
            onChange={e => setForm(f => ({ ...f, type: e.target.value }))}>
            {['CONTRACTOR', 'VENDOR', 'VIP', 'DELEGATE', 'NORMAL'].map(t =>
              <option key={t} value={t}>{t}</option>)}
          </select>
          <label>Photo:
            <input type="file" onChange={e => setPhoto(e.target.files[0])} />
          </label>
          <button>Create</button>
        </form>
      </div>

      <div className="card">
        <h3>Visits</h3>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Visitor</th>
              <th>Company</th>
              <th>Type</th>
              <th>Status</th>
              <th>Pass</th>
              <th>Photo</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {visits.map(v => (
              <tr key={v.id}>
                <td>{v.id}</td>
                <td>{v.visitor?.name}</td>
                <td>{v.visitingCompany?.name}</td>
                <td>{v.type}</td>
                <td>{v.status}</td>
                <td>{v.passCode}</td>
                <td>
                  {v.visitor?.photoPath
                    ? <img
                        style={{ width: 48 }}
                        src={v.visitor.photoPath}   // ✅ already full URL
                        alt="visitor"
                      />
                    : '-'}
                </td>
                <td>
                  {v.status === 'PENDING_APPROVAL' && <button onClick={() => approve(v.id)}>Approve</button>}
                  {v.status === 'APPROVED' && <button onClick={() => checkin(v.id)}>Check In</button>}
                  {v.status === 'CHECKED_IN' && <button onClick={() => checkout(v.id)}>Check Out</button>}
                  <button onClick={() => downloadPass(v.id)}>Download Pass</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
