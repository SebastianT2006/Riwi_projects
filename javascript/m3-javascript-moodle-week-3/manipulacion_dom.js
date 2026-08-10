// ===== TASK 2: Selección e inspección =====
const inputNota = document.getElementById('notaInput');
const btnAgregar = document.getElementById('agregarBtn');
const ulNotas = document.getElementById('listaNotas');

console.log("Input:", inputNota);
console.log("Botón:", btnAgregar);
console.log("UL:", ulNotas);

// ===== TASK 5: Inicializamos arreglo de notas desde localStorage =====
let notas = [];

// ===== TASK 3/4: Función para crear <li> con nota y botón eliminar =====
const crearLi = (textoNota) => {
    const li = document.createElement('li');
    li.textContent = textoNota;

    const btnEliminar = document.createElement('button');
    btnEliminar.textContent = 'Eliminar';
    btnEliminar.classList.add('nota-btn');

    btnEliminar.addEventListener('click', () => {
        ulNotas.removeChild(li);
        console.log(`Nota eliminada: "${textoNota}"`);
        notas = notas.filter(n => n !== textoNota);
        localStorage.setItem('notas', JSON.stringify(notas));
    });

    li.appendChild(btnEliminar);
    ulNotas.appendChild(li);
};

// ===== TASK 5: Cargar notas desde Local Storage =====
const cargarNotas = () => {
    const notasGuardadas = localStorage.getItem('notas');
    if (notasGuardadas) {
        notas = JSON.parse(notasGuardadas);
        notas.forEach(nota => crearLi(nota));
        console.log(`Se cargaron ${notas.length} nota(s) desde Local Storage.`);
    }
};

cargarNotas(); // <-- Ahora se llama después de declarar crearLi

// ===== TASK 3: Agregar nota =====
btnAgregar.addEventListener('click', () => {
    const valor = inputNota.value.trim();
    if (valor === '') {
        alert('El campo no puede estar vacío.');
        return;
    }

    crearLi(valor);

    notas.push(valor);
    localStorage.setItem('notas', JSON.stringify(notas));

    console.log(`Nota agregada: "${valor}"`);

    inputNota.value = '';
    inputNota.focus();
});
