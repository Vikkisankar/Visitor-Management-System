import React, { useEffect, useState } from 'react'
import API from '../services/api'

export default function Companies(){
  const [list,setList]=useState([]), 
        [name,setName]=useState(''),
        [address,setAddress]=useState('')

  useEffect(()=>{ 
    API.get('/companies').then(r=>setList(r.data)) 
  },[])

  async function add(){ 
    if(!name || !address) return alert("Please enter both name and address")
    await API.post('/companies', { name, address }) 
    setName('') 
    setAddress('')
    setList((await API.get('/companies')).data) 
  }

  return (
    <div>
      <div className="card">
        <h3>Companies</h3>
        <input 
          placeholder="Company name" 
          value={name} 
          onChange={e=>setName(e.target.value)}
        />
        <input 
          placeholder="Company address" 
          value={address} 
          onChange={e=>setAddress(e.target.value)}
        />
        <button onClick={add}>Add</button>
      </div>

      <div className="card">
        <table>
          <thead>
            <tr><th>ID</th><th>Name</th><th>Address</th></tr>
          </thead>
          <tbody>
            {list.map(c=>
              <tr key={c.id}>
                <td>{c.id}</td>
                <td>{c.name}</td>
                <td>{c.address}</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  )
}
