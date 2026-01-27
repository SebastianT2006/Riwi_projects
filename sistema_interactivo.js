// Solicito el nombre y la edad al usuario
let names = prompt("Ingrese tu nombre: ");
let age = parseInt(prompt("Ingrese tu edad"));
// Comparo si la edad es un numero válido y si el nombre o la edad no está vacío junto con si la edad es un decimal
if(isNaN(age) || age =="" || names=="" ){
console.error("Error: Por favor, ingresa una edad válida en números.");
// Si todo es válido, procedo a verificar si es mayor o menor de edad
}else{
    if((age)<=0){
        alert("Error: no has nacido tontitooooo.");
    }
    else if(Number(age)<18){
        alert(`Hola ${names}, eres menor de edad. ¡Sigue aprendiendo y disfrutando del código!`);
    }else{
        alert(`Hola ${names}, eres mayor de edad. ¡Prepárate para grandes oportunidades en el mundo de la programación!`);
    }
    console.log(`Valido. tu nombres es ${names} y tienes ${age} años`);
}