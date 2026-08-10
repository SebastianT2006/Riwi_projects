// ==============================
// GESTOR DE PRODUCTOS
// ==============================

// ==============================
// VARIABLES GLOBALES
// ==============================

let productos = [];
const API_URL = "http://localhost:3000/productos";

// ==============================
// REFERENCIAS AL DOM
// ==============================

const form = document.getElementById("productForm");
const nameInput = document.getElementById("productName");
const priceInput = document.getElementById("productPrice");
const productList = document.getElementById("productList");
const syncButton = document.getElementById("syncApi");

// ==============================
// INICIALIZACIÓN
// ==============================

document.addEventListener("DOMContentLoaded", () => {
  cargarDesdeLocalStorage();
  renderizarProductos();
  console.log("Aplicación iniciada");
});

// ==============================
// EVENTOS
// ==============================

// Agregar producto
form.addEventListener("submit", (e) => {
  e.preventDefault();

  const nombre = nameInput.value.trim();
  const precio = priceInput.value.trim();

  // Validaciones
  if (nombre === "" || precio === "") {
    alert("Todos los campos son obligatorios");
    return;
  }

  if (precio <= 0) {
    alert("El precio debe ser mayor a 0");
    return;
  }

  const producto = {
    id: Date.now(),
    nombre: nombre,
    precio: Number(precio)
  };

  productos.push(producto);
  guardarEnLocalStorage();
  renderizarProductos();

  // Guardar en API (si falla, no rompe la app)
  crearProductoAPI(producto).catch(() => {
    console.warn("No se pudo guardar en la API, pero sí localmente");
  });

  form.reset();
});

// Sincronizar con API (GET)
syncButton.addEventListener("click", () => {
  obtenerProductosAPI();
});

// ==============================
// FUNCIONES DOM
// ==============================

function renderizarProductos() {
  productList.innerHTML = "";

  productos.forEach((producto) => {
    const li = document.createElement("li");
    li.textContent = `${producto.nombre} - $${producto.precio}`;

    const btnEliminar = document.createElement("button");
    btnEliminar.textContent = "Eliminar";
    btnEliminar.style.marginLeft = "10px";

    btnEliminar.addEventListener("click", () => {
      eliminarProducto(producto.id);
    });

    li.appendChild(btnEliminar);
    productList.appendChild(li);
  });
}

function eliminarProducto(id) {
  productos = productos.filter((producto) => producto.id !== id);
  guardarEnLocalStorage();
  renderizarProductos();
  eliminarProductoAPI(id);
}

// ==============================
// LOCAL STORAGE
// ==============================

function guardarEnLocalStorage() {
  localStorage.setItem("productos", JSON.stringify(productos));
}

function cargarDesdeLocalStorage() {
  const data = localStorage.getItem("productos");
  if (data) {
    productos = JSON.parse(data);
  }
}

// ==============================
// FETCH API (CRUD)
// ==============================

// GET
async function obtenerProductosAPI() {
  try {
    const response = await fetch(API_URL);
    const data = await response.json();
    console.log("GET productos desde API:", data);
  } catch (error) {
    console.error("Error en GET:", error);
  }
}

// POST
async function crearProductoAPI(producto) {
  const response = await fetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(producto)
  });

  if (!response.ok) {
    throw new Error("Error al guardar en API");
  }

  const data = await response.json();
  console.log("POST producto:", data);
}

// DELETE
async function eliminarProductoAPI(id) {
  try {
    await fetch(`${API_URL}/${id}`, {
      method: "DELETE"
    });
    console.log("DELETE producto ID:", id);
  } catch (error) {
    console.error("Error en DELETE:", error);
  }
}
