#Creo la lista donde voy a guardar los diccionarios
inventario=[]
#defino las funciones junto con sus instrucciones antes de ser llamadas
def agregar_producto ():
    producto = {}

    producto["nombre"] = input("Ingrese el nombre del producto: ")
    while True:
        try:
            producto["precio"] = float(input("Ingrese el precio del producto: "))
            break
        except ValueError:
            print("error")
            continue
    while True:
        try:    
            producto["cantidad"] = int(input("Ingrese la cantidad: "))
            break
        except ValueError:
            continue
    return producto

def mostrar_inventario ():
    if len(inventario) == 0:
            print("No hay productos en el inventario")
    else:
            for i in inventario:
                print(f"nombre: {i['nombre']} | precio: {i['precio']} | cantidad: {i['cantidad']}")

def calcular_inventario ():
    sum_total=0
    price=0
    if len(inventario) == 0:
            print("No hay productos en el inventario")
    else:
        print(f"tienes en total {len(inventario)} producto(s) registrados")
        for i in inventario:
            price = i['precio']*i['cantidad']
            sum_total += price
            print(f"nombre: {i['nombre']} y un precio de {price}")
        print(f"Su precio total es de {sum_total}")
        

        

#Entro al primer ciclo para que el menu y la opciones se vuelven a preguntar infinitamente hasta
#  que el usuario se salga
while True:
#creo una variable en True al principio de el ciclo para poder reutilizarla en diferentes campos
    go_on = True
#muestro las opciones
    print("1. Agregar un producto")
    print("2. Mostrar inventario")
    print("3. Calcular estadísticas")
    print("4. Salir")
#el usuario escoge la Opcion deseada
    option = input("\nEscoja una opción: ")
#Si la opcion es 1 se devuelve a la funcion agregar_producto y los diccionarios los metemos dentro de una lista
    if option == "1":
        while go_on:
            inventario.append(agregar_producto())
#preguntamos si desea agregar mas productos, si es asi se repite el ciclo llamando de nuevo a la funcion
            quest_1 = input("Desea agregar otro producto?: s/n ").lower()
            if quest_1 != "s":
                go_on = False
#si la opcion es 2 llamamos a la funcion mostrar_inventario a lo cual retorna la lista que esta cargada de diccionarios
    elif option == "2":
        mostrar_inventario()        

#Si la opcion es 3 llamamos la funcion calcular_inventario quien retorna el precio total y cuantos productos posee
    elif option == "3":
        calcular_inventario()

        
#si la opcion es 4 rompemos el ciclo
    elif option == "4":
        print("Saliendo...")
        break
#si la opcion es no es ninguna imprime opcion no valida y vuelve a preguntar las opciones
    else:
        print("Opcion no valida.")


            

