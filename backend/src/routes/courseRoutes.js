const express = require("express");
const courseController = require("../controllers/courseController");

const router = express.Router();

// alamat lengkapnya jadi /courses (lihat app.use di index.js)
router.get("/", courseController.getAllCourses);
router.post("/", courseController.createCourse);

module.exports = router;
