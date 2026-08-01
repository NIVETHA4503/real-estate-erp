import cors from "cors";
import express from "express";

const app = express();
const PORT = process.env.PORT || 3001;

const properties = [
  {
    id: 1,
    name: "Sunset Apartments",
    address: "123 Main St, Austin, TX",
    type: "Residential",
    units: 24,
    status: "Active",
  },
  {
    id: 2,
    name: "Harbor View Plaza",
    address: "456 Bay Rd, Seattle, WA",
    type: "Commercial",
    units: 8,
    status: "Active",
  },
];

let nextId = 3;

app.use(cors());
app.use(express.json());

app.get("/api/health", (_req, res) => {
  res.json({ status: "ok", service: "real-estate-erp-api" });
});

app.get("/api/properties", (_req, res) => {
  res.json(properties);
});

app.post("/api/properties", (req, res) => {
  const { name, address, type, units, status } = req.body;

  if (!name?.trim() || !address?.trim()) {
    res.status(400).json({ error: "name and address are required" });
    return;
  }

  const property = {
    id: nextId++,
    name: name.trim(),
    address: address.trim(),
    type: type?.trim() || "Residential",
    units: Number.isFinite(Number(units)) ? Number(units) : 1,
    status: status?.trim() || "Active",
  };

  properties.push(property);
  res.status(201).json(property);
});

app.listen(PORT, () => {
  console.log(`API listening on http://localhost:${PORT}`);
});
