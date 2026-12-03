const express = require("express");
const cors = require("cors");
const http = require("http");
const path = require("path");
const fs = require("fs");
const jwt = require("jsonwebtoken");
const { Server } = require("socket.io");

const PORT = 3000;
const SECRET = "petradar-secret-schimba-ma";
const FILE = path.join(__dirname, "pets.json");
const UPLOADS = path.join(__dirname, "uploads");
fs.mkdirSync(UPLOADS, { recursive: true });

const users = [
  { id: 1, username: "ana", password: "1234" },
  { id: 2, username: "ion", password: "1234" },
];

const app = express();
app.use(cors(), express.json({ limit: "5mb" }));
app.use(
  express.static(path.join(__dirname, "../../ionic/petradar-client/www")),
);
app.use("/uploads", express.static(UPLOADS));

const server = http.createServer(app);
const io = new Server(server, { cors: { origin: "*" } });

let pets = [];
try {
  pets = JSON.parse(fs.readFileSync(FILE, "utf8"));
} catch (e) {}
pets.forEach((p) => {
  p.userId = p.userId || 1;
}); // animalele vechi ii apartin lui "ana"

const save = () => fs.writeFileSync(FILE, JSON.stringify(pets, null, 2));
const emit = (req, event, pet) => io.to("user:" + req.user.id).emit(event, pet); // doar proprietarul

app.get("/api/ping", (req, res) => res.json({ ok: true }));

app.post("/api/login", (req, res) => {
  const { username, password } = req.body || {};
  const u = users.find(
    (x) => x.username === username && x.password === password,
  );
  if (!u)
    return res.status(401).json({ error: "Date de autentificare gresite" });
  res.json({
    token: jwt.sign({ id: u.id, username }, SECRET, { expiresIn: "2h" }),
    id: u.id,
    username,
  });
});

// toate rutele /api/pets cer token valid; req.mine = animalele utilizatorului
app.use("/api/pets", (req, res, next) => {
  try {
    req.user = jwt.verify(
      (req.headers.authorization || "").replace("Bearer ", ""),
      SECRET,
    );
  } catch (e) {
    return res.status(401).json({ error: "Neautorizat" });
  }
  req.mine = pets.filter((p) => p.userId === req.user.id);
  next();
});

// gaseste animalul din URL (doar daca e al utilizatorului) sau raspunde 404
function petOr404(req, res, next) {
  req.pet = req.mine.find((p) => p.id === parseInt(req.params.id));
  return req.pet ? next() : res.status(404).json({ error: "Not found" });
}

app.post("/api/photos", (req, res) => {
  try {
    jwt.verify(
      (req.headers.authorization || "").replace("Bearer ", ""),
      SECRET,
    );
  } catch (e) {
    return res.status(401).json({ error: "Neautorizat" });
  }
  const m = /^data:image\/jpeg;base64,(.+)$/.exec(
    (req.body || {}).dataUrl || "",
  );
  if (!m) return res.status(400).json({ error: "Poză invalidă" });

  const name = Date.now() + ".jpg";
  fs.writeFileSync(path.join(UPLOADS, name), Buffer.from(m[1], "base64"));
  res.status(201).json({ url: "/uploads/" + name });
});

// GET /api/pets?page=1&limit=10&search=max&status=pierdut
app.get("/api/pets", (req, res) => {
  const page = Math.max(parseInt(req.query.page) || 1, 1);
  const limit = Math.min(Math.max(parseInt(req.query.limit) || 10, 1), 100);
  const q = (req.query.search || "").toLowerCase().trim();

  const list = req.mine
    .filter(
      (p) =>
        (!req.query.status || p.status === req.query.status) &&
        (!q ||
          [p.name, p.species, p.location, p.description]
            .join(" ")
            .toLowerCase()
            .includes(q)),
    )
    .sort((a, b) => b.id - a.id); // cele mai noi primele

  res.json({
    items: list.slice((page - 1) * limit, page * limit),
    total: list.length,
    page,
    hasMore: page * limit < list.length,
  });
});

app.get("/api/pets/:id", petOr404, (req, res) => res.json(req.pet));

app.post("/api/pets", (req, res) => {
  // id si userId se pun DUPA req.body, ca sa nu poata fi falsificate de client
  const pet = { ...req.body, id: Date.now(), userId: req.user.id };
  pets.push(pet);
  save();
  emit(req, "pet:created", pet);
  res.status(201).json(pet);
});

app.put("/api/pets/:id", petOr404, (req, res) => {
  Object.assign(req.pet, req.body, { id: req.pet.id, userId: req.user.id });
  save();
  emit(req, "pet:updated", req.pet);
  res.json(req.pet);
});

app.delete("/api/pets/:id", petOr404, (req, res) => {
  pets.splice(pets.indexOf(req.pet), 1);
  save();
  emit(req, "pet:deleted", req.pet);
  res.json(req.pet);
});

// ---------- WebSocket securizat: fiecare utilizator intra in "camera" lui ----------
io.use((socket, next) => {
  try {
    socket.user = jwt.verify((socket.handshake.auth || {}).token, SECRET);
    next();
  } catch (e) {
    next(new Error("unauthorized"));
  }
});

io.on("connection", (socket) => socket.join("user:" + socket.user.id));

server.listen(PORT, () => console.log(`Server pe http://localhost:${PORT}`));
