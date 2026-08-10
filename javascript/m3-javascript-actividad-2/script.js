
// LLamo a los elementos del DOM
const tabla = document.getElementById("nameList"); // ✅ tbody (Para que los titulos no se borren)
const users = JSON.parse(localStorage.getItem("users")) || [];
const botone = document.getElementById("button");// ✅ botón agregar


/* =========================
  RENDER TABLA
========================= */
function renderTable() { //creo la funcion para renderizar la tabla
  tabla.innerHTML = "";// Limpia el contenido actual de la tabla para que no se dupliquen los datos

  users.forEach((element, index) => {// Recorre el arreglo de usuarios elemento por elemento y la longitud del arreglo
    // Crea una fila de tabla para cada usuario
   // agrego un data-index para identificar cada fila
   // muestra el índice +1 para que empiece en 1 y no en 0
   // muestra el apellido
   // muestra el nombre
    const row = `
    <tr data-index="${index}">
      <th>${index + 1}</th>
      <td>${element.names}</td>
      <td>${element.lastnames}</td>
      <td>${element.email}</td>
      <td>

<!-- INFO -->
<button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#modalInfo${index}">
  INFORMACIÓN
</button>

<div class="modal fade" id="modalInfo${index}">
  <div class="modal-dialog">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title">INFORMACIÓN</h5>
        <button class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <p><b>Nombre:</b> ${element.names}</p>
        <p><b>Apellido:</b> ${element.lastnames}</p>
        <p><b>Correo:</b> ${element.email}</p>
      </div>
    </div>
  </div>
</div>

<!-- EDIT -->
<button class="btn btn-warning" data-bs-toggle="modal" data-bs-target="#modalEdit${index}">
  Editar
</button>

<div class="modal fade" id="modalEdit${index}">
  <div class="modal-dialog">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title">Editar usuario</h5>
        <button class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <label for="changeName${index}">Editar Nombre de Usuario:</label>
        <input class="form-control mb-2"
          id="changeName${index}"
          value="${element.names}">
        <label for="changeLast${index}">Editar Apellido de Usuario:</label>
        <input class="form-control mb-2"
          id="changeLast${index}"
          value="${element.lastnames}">
        <label for="changeEmail${index}">Editar Email de Usuario:</label>
        <input class="form-control mb-2"
          id="changeEmail${index}"
          value="${element.email}">

        <button class="btn btn-success btn-save" data-index="${index}">
          Guardar
        </button>

      </div>
    </div>
  </div>
</div>

<button class="btn btn-danger btn-delete">Eliminar</button>

      </td>
    </tr>`;
    tabla.innerHTML += row;
  });
}



/* =========================
   AGREGAR USUARIO
========================= */
botone.addEventListener("click", function () {

  const namesInput = document.getElementById("names");
  const lastnamesInput = document.getElementById("lastnames");
  const emailInput = document.getElementById("email");

  const names = namesInput.value.trim();
  const lastnames = lastnamesInput.value.trim();
  const email = emailInput.value.trim();

  if (names !== "" && lastnames !== "" && email !== "") {

    // ✅ clases bootstrap
    namesInput.classList.add("is-valid");
    lastnamesInput.classList.add("is-valid");
    emailInput.classList.add("is-valid");
    emailInput.classList.remove("is-invalid");
    namesInput.classList.remove("is-invalid");
    lastnamesInput.classList.remove("is-invalid");

    Swal.fire({
      title: "Good job!",
      text: "User added successfully",
      icon: "success"
    });

    const new_user = { names, lastnames, email };

    users.push(new_user);
    localStorage.setItem("users", JSON.stringify(users));

    console.log("📦 Arreglo después de agregar:", users);

    renderTable();
    namesInput.value = "";
    lastnamesInput.value = "";
    emailInput.value = "";
    


  } else {

    // ❌ campos vacíos
    namesInput.classList.add("is-invalid");
    lastnamesInput.classList.add("is-invalid");
    emailInput.classList.add("is-invalid");
    namesInput.classList.remove("is-valid");
    lastnamesInput.classList.remove("is-valid");
    emailInput.classList.remove("is-valid");

    Swal.fire({
      title: "Error",
      text: "Name and lastname are required",
      icon: "error"
    });
  }
});


/* =========================
   ELIMINAR USUARIO
========================= */
tabla.addEventListener("click", function (e) {
  if (e.target.classList.contains("btn-delete")) {
    const fila = e.target.closest("tr");
    const index = fila.dataset.index;

    console.log("🗑️ Eliminando índice:", index);

    Swal.fire({
      title: "¿Estás seguro?",
      text: "Este usuario será eliminado",
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#d33",
      cancelButtonColor: "#3085d6",
      confirmButtonText: "Sí, eliminar"
    }).then((result) => {
      if (result.isConfirmed) {
        const eliminado = users.splice(index, 1);

        console.log("❌ Usuario eliminado:", eliminado);
        console.log("📦 Arreglo después de eliminar:", users);

        renderTable();
        Swal.fire("Eliminado", "El usuario fue eliminado", "success");
      }
    });
  }
});


/* =========================
  EDITAR USUARIO
========================= */
tabla.addEventListener("click", function (e) {

  if (e.target.classList.contains("btn-save")) {

    const index = e.target.dataset.index;

    const name = document.getElementById(`changeName${index}`).value.trim();
    const last = document.getElementById(`changeLast${index}`).value.trim();
    const email = document.getElementById(`changeEmail${index}`).value.trim();

    if (name==""||name==null ||name==undefined || last==""||last==null ||last==undefined || email ==""||email==null ||email==undefined) {
      Swal.fire("Error", "Todos los campos son obligatorios", "error");
      return; //puedo poner el else en toda la logica de abajo pero con el return ya no hace falta
    }

    users[index].names = name;
    users[index].lastnames = last;
    users[index].email = email;

    const modalEl = document.getElementById(`modalEdit${index}`);
    const modal = bootstrap.Modal.getOrCreateInstance(modalEl);

    // ✅ CIERRA PRIMERO
    modal.hide();

    // ✅ LUEGO RENDERIZA
    renderTable();
    Swal.fire("Actualizado", "Usuario editado correctamente", "success");
  }
});



//     Swal.fire({
//       title: "Editar Usuario",
//       html: `
//         <input id="editName" class="swal2-input" placeholder="Nuevo nombre" value="${users[index].names}">
//         <input id="editLastName" class="swal2-input" placeholder="Nuevo apellido" value="${users[index].lastnames}">
//         <input id="editEmail" class="swal2-input" placeholder="Nuevo correo" value="${users[index].email}">
//       `,
//       showCancelButton: true,
//       confirmButtonText: "Guardar",
//       preConfirm: () => {
//         const editName = document.getElementById("editName").value.trim();
//         const editLastName = document.getElementById("editLastName").value.trim();
//         const editEmail = document.getElementById("editEmail").value.trim();

//         if (!editName || !editLastName || !editEmail) {
//           Swal.showValidationMessage("Todos los campos son obligatorios");
//           return false;
//         }

//         return { editName, editLastName, editEmail };
//       }
//     }).then((result) => {
//       if (result.isConfirmed) {
//         users[index].names = result.value.editName;
//         users[index].lastnames = result.value.editLastName;
//         users[index].email = result.value.editEmail;

//         renderTable();
//         Swal.fire("Actualizado", "Usuario editado correctamente", "success");
//       }
//     });
//   }


