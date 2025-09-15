import React, { useEffect, useState } from "react";
import axios from "axios";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from "recharts";

const Dashboard = () => {
  const [data, setData] = useState(null);

  useEffect(() => {
    axios
      .get("http://localhost:8080/api/visits/dashboard")
      .then((response) => setData(response.data))
      .catch((error) => console.error("Error fetching dashboard:", error));
  }, []);

  if (!data) {
    return <p className="text-center text-gray-500">Loading dashboard...</p>;
  }

  // ✅ Prepare data for charts
  const companyData = Object.entries(data.visitsByCompany).map(([name, value]) => ({
    name,
    value,
  }));

  const typeData = Object.entries(data.visitsByType).map(([name, value]) => ({
    name,
    value,
  }));

  const COLORS = ["#0088FE", "#00C49F", "#FFBB28", "#FF8042"];

  return (
    <div className="p-6 grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      {/* Summary Cards */}
      <div className="shadow-lg rounded-2xl p-4 text-center bg-white">
        <h3 className="text-xl font-semibold">Total Visits</h3>
        <p className="text-3xl font-bold text-blue-600">{data.totalVisits}</p>
      </div>

      <div className="shadow-lg rounded-2xl p-4 text-center bg-white">
        <h3 className="text-xl font-semibold">Active Visits</h3>
        <p className="text-3xl font-bold text-green-600">{data.activeVisits}</p>
      </div>

      <div className="shadow-lg rounded-2xl p-4 text-center bg-white">
        <h3 className="text-xl font-semibold">Pending</h3>
        <p className="text-3xl font-bold text-yellow-600">{data.pendingVisits}</p>
      </div>

      <div className="shadow-lg rounded-2xl p-4 text-center bg-white">
        <h3 className="text-xl font-semibold">Completed</h3>
        <p className="text-3xl font-bold text-gray-600">{data.completedVisits}</p>
      </div>

      {/* Charts */}
      <div className="col-span-1 md:col-span-2 bg-white shadow-lg rounded-2xl p-6">
        <h3 className="text-lg font-semibold mb-4">Visits by Company</h3>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={companyData}>
            <XAxis dataKey="name" />
            <YAxis />
            <Tooltip />
            <Bar dataKey="value" fill="#3b82f6" radius={[8, 8, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>

      <div className="col-span-1 md:col-span-2 bg-white shadow-lg rounded-2xl p-6">
        <h3 className="text-lg font-semibold mb-4">Visits by Type</h3>
        <ResponsiveContainer width="100%" height={300}>
          <PieChart>
            <Pie
              data={typeData}
              dataKey="value"
              nameKey="name"
              cx="50%"
              cy="50%"
              outerRadius={100}
              label
            >
              {typeData.map((entry, index) => (
                <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
              ))}
            </Pie>
            <Tooltip />
          </PieChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
};

export default Dashboard;
