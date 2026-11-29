const prisma = require("../prisma");

// GET /courses -> daftar semua course untuk Menu Utama
async function getAllCourses(req, res) {
  try {
    const courses = await prisma.course.findMany({
      orderBy: { createdAt: "desc" },
      include: {
        pembuat: { select: { id: true, nama: true } }, // password jangan ikut dikirim
      },
    });
    res.json(courses);
  } catch (error) {
    console.error(error);
    res.status(500).json({ message: "Gagal mengambil data course" });
  }
}

module.exports = { getAllCourses };
