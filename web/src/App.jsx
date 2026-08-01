import { useEffect, useState } from "react";

const emptyForm = {
  name: "",
  address: "",
  type: "Residential",
  units: "1",
  status: "Active",
};

export default function App() {
  const [properties, setProperties] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  async function loadProperties() {
    setLoading(true);
    setError("");
    try {
      const response = await fetch("/api/properties");
      if (!response.ok) throw new Error("Failed to load properties");
      setProperties(await response.json());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadProperties();
  }, []);

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");

    try {
      const response = await fetch("/api/properties", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(form),
      });

      if (!response.ok) {
        const body = await response.json().catch(() => ({}));
        throw new Error(body.error || "Failed to create property");
      }

      setForm(emptyForm);
      await loadProperties();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main>
      <header>
        <h1>Real Estate ERP</h1>
        <p className="subtitle">Property portfolio overview</p>
      </header>

      {error && <div className="error">{error}</div>}

      <section className="card">
        <h2>Add property</h2>
        <form onSubmit={handleSubmit}>
          <label>
            Name
            <input
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              placeholder="Lakeside Villas"
              required
            />
          </label>
          <label>
            Address
            <input
              value={form.address}
              onChange={(e) => setForm({ ...form, address: e.target.value })}
              placeholder="789 Lake Dr, Denver, CO"
              required
            />
          </label>
          <label>
            Type
            <select
              value={form.type}
              onChange={(e) => setForm({ ...form, type: e.target.value })}
            >
              <option>Residential</option>
              <option>Commercial</option>
              <option>Mixed Use</option>
            </select>
          </label>
          <label>
            Units
            <input
              type="number"
              min="1"
              value={form.units}
              onChange={(e) => setForm({ ...form, units: e.target.value })}
            />
          </label>
          <label>
            Status
            <select
              value={form.status}
              onChange={(e) => setForm({ ...form, status: e.target.value })}
            >
              <option>Active</option>
              <option>Pending</option>
              <option>Inactive</option>
            </select>
          </label>
          <button type="submit">Create property</button>
        </form>
      </section>

      <section className="card">
        <h2>Properties</h2>
        {loading ? (
          <p>Loading properties...</p>
        ) : properties.length === 0 ? (
          <p>No properties yet.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Address</th>
                <th>Type</th>
                <th>Units</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {properties.map((property) => (
                <tr key={property.id}>
                  <td>{property.name}</td>
                  <td>{property.address}</td>
                  <td>{property.type}</td>
                  <td>{property.units}</td>
                  <td>
                    <span className="status">{property.status}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </main>
  );
}
