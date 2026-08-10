
maximo2 = None
maximo = None
estadistica=[]

def agregar_producto(inventario,nombre,precio,cantidad):
    """agrega un nuevo producto a un diccionario (products) a la lista (inventario)"""
    products={
        'nombre':nombre,
        'precio':precio,
        'cantidad':cantidad
    }
    inventario.append(products)

                    
def mostrar_inventario(inventario):
    """Muestra la lista (inventario), si esta vacia la muestra []"""
    
    if inventario==[]:
        print("inventario vacio")
    else:
        for i in inventario:
            print(f"Nombre del producto:{i['nombre']} | precio: {i['precio']} | cantidad: {i['cantidad']}")

def busca_producto(inventario,nombre):
    """Recorre la lista (inventario) hasta que encuentra el nombre del producto, si lo encuentra imprime su informacion"""
    for i in inventario:
        if nombre==i['nombre']:
            encontrado=True
            break
        else:
            encontrado=False
    if encontrado==False:
        print("producto no registrado")
    else:
        print(f"Nombre del producto:{i['nombre']} | precio: {i['precio']} | cantidad: {i['cantidad']}")
        
def actualizar_producto(inventario,nombre,newPrice,newCant):
    """ recorre la lista (inventario) si encuentra el producto actualiza precio y cantidad"""
    for i in inventario:
        if nombre==i['nombre']:
            encontrado=True
            break
        else:
            encontrado=False
    if encontrado==False:
        print("producto no registrado")
    else:
        try:
            newPrice=float(input("Ingrese nuevo precio: "))
            newCant=int(input("Ingrese una nueva cantidad del producto: "))
        except:
            print("dato erroneo, tienen que ser valores numericos")

        i.update({'precio': newPrice, 'cantidad': newCant})

def eliminar_producto (inventario,nombre):
    """si encuentra el nombre en la lista elimina la posicion de esta"""
    for i in inventario:
        if nombre==i['nombre']:
            encontrado=True
            break
        else:
            encontrado=False
    if encontrado==False:
        print("producto no registrado")
    else:
        inventario.remove(i)
        
def calcular_estadisticas(inventario):
    """crea unn for donde recorre la lista e imprime suma total, cantidad total precio mayor y producto con mayor cantidad"""
    costTotal = 0
    cantTotal = 0

    maximo = None       # precio máximo
    nombre_max = ""     # nombre del producto más caro

    maximo2 = None      # mayor cantidad
    nombre_max2 = ""    # nombre del producto con más stock

    for p in inventario:
        # Suma total de costo y cantidad
        deuda = p['precio'] * p['cantidad']
        costTotal += deuda
        cantTotal += p['cantidad']

        # Producto más costoso
        if maximo is None or p['precio'] > maximo:
            maximo = p['precio']
            nombre_max = p['nombre']

        # Producto con mayor stock
        if maximo2 is None or p['cantidad'] > maximo2:
            maximo2 = p['cantidad']
            nombre_max2 = p['nombre']
    estadistica = (costTotal, cantTotal, nombre_max, nombre_max2)
    return estadistica

    


