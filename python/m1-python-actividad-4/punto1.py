# Instrucciones

# Preguntar cuántos productos ingresará el usuario
# Por cada producto solicitar:
# nombre
# precio
# ¿está vencido? (sí/no)
carShop=[]
sum_total=0


products=int(input("Digite la cantidad de productos que desea agregar: "))
for i in range (products):
    info={}
    info ["Name"] = input("ingrese nombre del producto")
    info ["price"]=int(input("Ingrese el precio del producto"))
    info["cantidad"]=int(input(f"Ingrese la cantidad del producto  que desea agregar"))
    carShop.append(info)

    expried = input("Esta vencido? si/no").lower()
    if expried != "si":
        print("producto agregado con exito")
    else:
        carShop.pop()
    
for a in carShop:
    sum_total+=a['price']*a['cantidad']

print(sum_total)
print(carShop)
