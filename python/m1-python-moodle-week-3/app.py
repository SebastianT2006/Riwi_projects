inventario=[]
import servicios
import archivos




while True:
    print("\n--- MENU ---")
    print("1. agregar producto")
    print("2. mostrar productos")
    print("3. buscar producto")
    print("4. actualizar")
    print("5. eliminar")
    print("6. estadisticas")
    print("7. guardar csv")
    print("8. cargar csv")
    print("9. salir")
    opcion=input("seleccione una opcion: ")
    match opcion:
        case "1":
            while True:
                name=input("ingrese el Nombre del producto: o salir para volver al menu: " ).lower()
                if name=="salir":
                    break
                else:
                    try:
                        precio=float(input("ingrese el precio del producto: "))
                        if precio<=0:
                            print("error, no se puede ingresar un valor negativo")
                            break

                        cantidad=int(input("ingrese el cantidad del producto: "))
                        if cantidad<=0:
                            print("error, no se puede ingresar un valor negativo")
                            break                        
                        servicios.agregar_producto(inventario,name,precio,cantidad)
                    except:
                        print("error, el valor debe ser numerico")
                    
                    

        case "2":
            servicios.mostrar_inventario(inventario)
        
        case "3":
            while True:
                nombre=input("Ingrese el nombre que desea buscar o salir para volver al menu: ").lower()
                if nombre=="salir":
                    break
                else:
                    servicios.busca_producto(inventario,nombre)

        case "4":
            while True:
                nombre=input("ingrese el nombre que desea actualizar o salir para volver al menu: ")
                if nombre=="salir":
                    break
                else:
                    newPrice=None
                    newCant=None
                    servicios.actualizar_producto(inventario,nombre,newPrice,newCant)
        case "5":
            while True:
                nombre=input("ingrese el nombre que desea eliminar o salir para volver al menu: ")
                if nombre=="salir":
                    break
                else:
                    servicios.eliminar_producto(inventario,nombre)
        case "6":
            caso6=servicios.calcular_estadisticas(inventario)
            print(f"Valor total del inventario: {caso6[0]} \n Cantidad total de productos: {caso6[1]}\n Producto más costoso: {caso6[2]}\n Producto con mayor stock: {caso6[3]}")

        case "7":
            archivos.guardar_csv(inventario,ruta='m1_python_moodle_week3\inventario.csv')

        case "8":
            nuevo_inv, errores = archivos.cargar_csv("m1_python_moodle_week3\inventario.csv")

            if nuevo_inv is not None:
                inventario = archivos.aplicar_carga(inventario, nuevo_inv)
                print(f"\nProductos cargados: {len(nuevo_inv)}")
                print(f"Filas inválidas omitidas: {errores}")

        case "9":
            print("has cerrado sesion")

            break


            


