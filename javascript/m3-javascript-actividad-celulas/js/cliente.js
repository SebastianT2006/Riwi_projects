const API_POPULAR = "http://localhost:3000/Popular";

// 🧠 Guardamos el producto seleccionado
let productoSeleccionadoId = null;

/* =========================
   CARGAR PRODUCTOS
========================= */
async function cargarAutos() {
  const resPopular = await fetch(API_POPULAR);
  const popular = await resPopular.json();
  renderCars(popular, "car-list");
}

/* =========================
   RENDERIZAR CARDS
========================= */
function renderCars(lista, contenedorId) {
  const contenedor = document.getElementById(contenedorId);
  contenedor.innerHTML = "";

  lista.forEach(cartica => {
    if (cartica.status === "bien") {
      contenedor.innerHTML += `
        <div class="col-md-3 mb-4">
          <div class="card car-card border-3 border-white shadow-sm text-white">
            <div class="card-body">

              <div class="text-center">
                <h6 class="fw-bold mb-1">${cartica.title}</h6>
                <small>${cartica.categoria}</small>
              </div>

              <img src="${cartica.image}" class="img-fluid my-3">

              <div class="text-center">
                <strong>${cartica.precio}</strong>
              </div>

              <button 
                class="btn btn-danger w-100 mt-2"
                onclick="openModal('${cartica.title}', '${cartica.categoria}', '${cartica.precio}', '${cartica.id}')">
                Buy now
              </button>

            </div>
          </div>
        </div>
      `;
    }
  });
}

/* =========================
   ABRIR MODAL
========================= */
function openModal(title, categoria, precio, id) {
  document.getElementById("modalTitle").textContent = title;
  document.getElementById("modalCategory").textContent = categoria;
  document.getElementById("modalPrice").textContent = precio;

  productoSeleccionadoId = id;

  const modal = new bootstrap.Modal(document.getElementById("gameModal"));
  modal.show();
}

/* =========================
   BOTÓN WHATSAPP
========================= */
const btnWhatsapp = document.getElementById("btnWhatsapp");
btnWhatsapp.addEventListener("click", () => {
  const title = document.getElementById("modalTitle").textContent;
  const precio = document.getElementById("modalPrice").textContent;

  const telefono = "573122450606";
  const mensaje = `Hola, estoy interesado en comprar ${title} por ${precio}`;

  window.open(
    `https://wa.me/${telefono}?text=${encodeURIComponent(mensaje)}`,
    "_blank"
  );
});

/* =========================
   BOTÓN COMPRAR
========================= */
const btnBuy = document.getElementById("compra");

btnBuy.addEventListener("click", async () => {
  if (!productoSeleccionadoId) return;

  const confirmacion = await Swal.fire({
    title: "¿Comprar?",
    text: "¿Seguro que desea comprar este producto?",
    icon: "warning",
    showCancelButton: true,
    confirmButtonText: "Sí, comprar",
    cancelButtonText: "Cancelar"
  });

  if (!confirmacion.isConfirmed) return;

  const res = await fetch(`${API_POPULAR}/${productoSeleccionadoId}`);
  const producto = await res.json();

  if (producto.cantidad <= 0) {
    Swal.fire("Sin stock", "Este producto está agotado", "error");
    return;
  }

  const nuevaCantidad = producto.cantidad - 1;

  await fetch(`${API_POPULAR}/${productoSeleccionadoId}`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      cantidad: nuevaCantidad,
      status: nuevaCantidad === 0 ? "agotado" : "bien"
    })
  });

  Swal.fire("Compra realizada", "Producto comprado con éxito", "success");

  cargarAutos();

  // 🔒 Cerrar modal
  bootstrap.Modal.getInstance(
    document.getElementById("gameModal")
  ).hide();
});

/* =========================
   INICIAR
========================= */
cargarAutos();
