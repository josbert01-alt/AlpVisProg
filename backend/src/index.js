
require("dotenv").config();
const express = require("express");
const path = require("path");

const authRoutes = require("./routes/AuthRoutes");
const courseRoutes = require("./routes/courseRoutes");

const app = express();
const PORT = process.env.PORT || 3000;

// ---- Middleware ----
app.use(express.json());

// Middleware tambahan
app.use((req, res, next) => {
    next();
});

// ---- Static files ----
// Mengakses foto melalui /uploads/nama-file.jpg
app.use("/uploads", express.static(path.join(__dirname, "..", "uploads")));

// ---- Main route ----
app.get("/", (req, res) => {
    res.json({ message: "Server ALP jalan" });
});

// ---- API Routes ----
app.use("/courses", courseRoutes);
app.use("/auth", authRoutes);

// ---- Start server ----
app.listen(PORT, "0.0.0.0", () => {
    console.log(`Server jalan di http://localhost:${PORT}`);
});
