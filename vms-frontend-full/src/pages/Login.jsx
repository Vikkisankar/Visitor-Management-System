import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { login } from '../services/auth'

export default function Login(){
  const [email,setEmail]=useState(''), [password,setPassword]=useState('')
  const [err,setErr]=useState(null)
  const nav = useNavigate()
  async function submit(e){ e.preventDefault(); setErr(null); try{ await login(email,password); nav('/') }catch(e){ setErr(e?.response?.data?.message || e.message) } }
  return (<div className="card" style={{maxWidth:400}}><h3>Login</h3><form onSubmit={submit}><input placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)}/><input placeholder="Password" type="password" value={password} onChange={e=>setPassword(e.target.value)}/><button>Login</button>{err && <div className="small" style={{color:'red'}}>{err}</div>}</form></div>)
}
