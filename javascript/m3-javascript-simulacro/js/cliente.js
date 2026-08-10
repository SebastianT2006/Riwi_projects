const API_POPULAR = "http://localhost:3000/Popular";
const API_CARRITO = "http://localhost:3000/carrito";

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
        <div class="col-md-4">
          <div class="card car-card border-0 shadow-sm">
            <div class="card-body">

              <div class="d-flex justify-content-between">
                <div>
                  <h6 class="fw-bold mb-0">${cartica.title}</h6>
                </div>
              </div>

              <img src="${cartica.image}" class="img-fluid my-3">

              <div class="d-flex justify-content-between mt-2">
                <strong class="text-success">${cartica.precio}</strong>

                
              </div>
              <button type="button" 
                  class="btn btn-danger btn-buy bi bi-cart-plus w-100"
                  data-id="${cartica.id}">
                  add to order
                </button>
            </div>
          </div>
        </div>
      `;
    }
  });
}

/* =========================
   BOTÓN COMPRAR 
========================= */
document.addEventListener("click", async (e) => {
  e.preventDefault(); // ✅ evita cualquier refresco inesperado
  if (!e.target.classList.contains("btn-buy")) return;

  const productoId = e.target.dataset.id;

  // Obtener producto
  const res = await fetch(`${API_POPULAR}/${productoId}`);
  const producto = await res.json();
 
  if (producto.cantidad <= 0) {
    Swal.fire("Sin stock", "Producto agotado", "error");
    
  }

  // Obtener carrito
  const resCarrito = await fetch(API_CARRITO);
  const carrito = await resCarrito.json();

  const existe = carrito.find(p => p.productoId === producto.id);

  if (existe) {
    // Aumentar cantidad
    
    await fetch(`${API_CARRITO}/${existe.id}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        cantidad: existe.cantidad + 1
      })
    });
  } else {
    
    // Nuevo producto
    await fetch(API_CARRITO, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        productoId: producto.id,
        imagen: producto.image,
        title: producto.title,
        precio: producto.precio,
        cantidad: 1
      })
    });
  }


   Swal.fire({
  icon: "success",
  title: "Producto agregado al carrito",
  showConfirmButton: false,
  timer: 1500,
  timerProgressBar: true
});



mostrarCarrito();

});

/* =========================
   MOSTRAR CARRITO
========================= */
async function mostrarCarrito() {
  const res = await fetch(API_CARRITO);
  const carrito = await res.json();

  const contenedor = document.getElementById("carrito");
  contenedor.innerHTML = "";

  if (carrito.length === 0) {
    contenedor.innerHTML = "<p>El carrito está vacío 🛒</p>";
    return;
  }

  let total = 0;
  let tax = 0;

  carrito.forEach(item => {
    const precio = item.precio;
    const subtotal = precio * item.cantidad;
    tax+=(subtotal*8)/100;
    total += subtotal+tax;
    
    contenedor.innerHTML += `
      <div class="mb-3">
        <strong>${item.title}</strong><br>
        <img src="${item.imagen}" width="80"><br>
        Precio: $${precio.toLocaleString()}<br>
        Cantidad: ${item.cantidad}<br>
        Subtotal: $${subtotal.toLocaleString()}
        
      </div>
    `;
    
  });

contenedor.innerHTML += `
  <h4>Tax: $${tax.toLocaleString()}</h4>
  <h4>Total: $${total.toLocaleString()}</h4>
  <button type="button" class="btn btn-success btn-confirm">
    Confirm
  </button>
`;
}

/* =========================
   INICIAR
========================= */
cargarAutos();
mostrarCarrito();