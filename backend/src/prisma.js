// Satu PrismaClient saja untuk seluruh server (mirip ServiceLocator di Android)
const { PrismaClient } = require("@prisma/client");

const prisma = new PrismaClient();

module.exports = prisma;
