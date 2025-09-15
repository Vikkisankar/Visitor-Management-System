import React, { useEffect, useState } from 'react'
import API from '../services/api'

export default function Visitors(){
  const [list,setList]=useState([])
  useEffect(()=>{ API.get('/visitors').then(r=>setList(r.data)) },[])
  return (<div className="card"><h3>Visitors</h3><table><thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th></tr></thead><tbody>{list.map(v=>(<tr key={v.id}><td>{v.id}</td><td>{v.name}</td><td>{v.email}</td><td>{v.phone}</td></tr>))}</tbody></table></div>)
}
