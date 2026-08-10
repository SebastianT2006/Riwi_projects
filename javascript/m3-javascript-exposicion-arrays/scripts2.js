let names=[];
let button=document.getElementById("addName");
let busca=document.getElementById("searchName");

button.addEventListener("click", function(){
    let names_input=document.getElementById("nameInput").value;
    if (names_input != ""){
        names.push(names_input);
        document.querySelector("#namesList").innerHTML += `<li>${names_input}</li>`;
    }
});

busca.addEventListener("click", function(){
    let search_input=document.getElementById("buscar_nombre").value;
    if (search_input== "" || isNaN(search_input)){
        for (let i=0; i<=names.length; i++){
            if (names[i]==search_input){
                alert(`El nombre ${search_input} se encuentra en el índice: ${i}`);
            }

    }
}
    else if (search_input!=""){
        alert(`estas buscando a: ${names[search_input]}`);
    }

});
