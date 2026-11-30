require("dotenv").config();
const express = require("express");
const path = require("path");
const authRoutes = require("./routes/AuthRoutes"); 
const courseRoutes = require("./routes/courseRoutes");

const app = express();
const PORT = process.env.PORT || 3000;

// ---- middleware ----
app.use(express.json()); // supaya bisa baca body JSON dari Android

app.use((req, res, next) => {
    next();
});

// file foto di folder uploads bisa dibuka lewat http://localhost:3000/uploads/namafile.jpg
app.use("/uploads", express.static(path.join(__dirname, "..", "uploads")));

// ---- routes ----
app.get("/", (req, res) => {
  res.json({ message: "Server ALP jalan" });
});
app.use("/courses", courseRoutes);
app.use("/auth", authRoutes);

app.listen(PORT, () => {
  console.log(`Server jalan di http://localhost:${PORT}`);
});

