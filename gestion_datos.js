//crear objeto con claves y valores
const productos=[{
    id:1,
    categoria:"ropa",
    nombre:"camisa",
    precio:20000
}, {
    id:2,
    categoria:"ropa",
    nombre:"pantalon",
    precio:30000
}
, {
    id:3,
    categoria:"electronica",
    nombre:"televisor",
    precio:500000
}
];
//mostrar el objeto en la consola

//crear un conjunto (set) para eliminar duplicados
const numeros =[1,1,2,2,3,4,5,5,6];
const sinDuplicados = new Set(numeros);
sinDuplicados.add(43);
let prueba = sinDuplicados.has(3);//True
let prueba2 =sinDuplicados.has(65);//False
sinDuplicados.delete(1);//Elimina el 1 del conjunto

//recorrer el set con un for of
for (const numero of sinDuplicados) {
    console.log(numero);
}
//mostrar en consola
console.log(productos);
console.log(numeros);
console.log(sinDuplicados);
console.log(prueba);
console.log(prueba2);

const productosMap = new Map();

productos.forEach(function(producto) {
    if (!productosMap.has(producto.categoria)) {
        productosMap.set(producto.categoria, []);
    }

    productosMap.get(producto.categoria).push({
        id: producto.id,
        nombre: producto.nombre,
        precio: producto.precio
    });
});

console.log(productosMap);
console.log(productosMap.get('tecnologia')); // Devuelve undefined ya que no existe la categoría 'tecnologia'
console.log(productosMap.get('ropa')); // Devuelve el array de productos en la categoría 'ropa'