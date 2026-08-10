#ingresar nombre producto
nombre = input("Ingrese el nombre del producto: ")

# VALIDAR CANTIDAD
while True:
    #ingresar cantidad de unidades
    cantidad = int(input("Ingrese la cantidad de unidades: "))
    #validar si cantidad es <=0
    if cantidad <= 0:
        print("ERROR, NUMERO NO VALIDO")
    else:
        break 

# VALIDAR PRECIO
while True:
    #ingresar precio unitario
    precio = float(input("Ingrese el precio del producto: "))
    #validar si precio es <=0
    if precio <= 0:
        print("ERROR, NUMERO NO VALIDO")
    else:
        break  

# RESULTADO FINAL
print(f"Producto: {nombre} | Precio: {precio} | Cantidad: {cantidad} | Total: {cantidad * precio}")
