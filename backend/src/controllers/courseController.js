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

async function createCourse(req, res) {
    try {
        const { judul, deskripsi, gambar, pembuatId } = req.body;
        if (!judul || !deskripsi || !pembuatId) {
            return res.status(400).json({
                message: "Judul, deskripsi, dan pembuatId wajib diisi"
            });
        }

        const course = await prisma.course.create({
            data: {
                judul: judul,
                deskripsi: deskripsi,
                gambar: gambar || null,
                pembuatId: Number(pembuatId)
            },
            include: {
                pembuat: { select: { id: true, nama: true } }
            }
        });

        res.status(201).json(course);

    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Gagal membuat course"
        });
    }
}

module.exports = {
    getAllCourses,
    createCourse
};