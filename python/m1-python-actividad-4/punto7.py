paquetes=[]
normal=0
express=0
urgente=0


pack=int(input("Ingrese la cantidad de paquetes que desea ingresar"))
for i in range(pack):
    quest=input(f"su paquete {i} es de tipo 1. normal, 2. express o 3. urgente?: ").lower()
    paquetes.append([quest])

for i in paquetes:    
    if i[0]=="normal" or i[0]=="1":
        normal+=1
    elif i[0]=="express" or i[0]=="2":
        express+=1
    elif i[0]=="urgente" or i[0]=="3":
        urgente+=1


print(f"Usted tiene {normal} paquete(s) normale(s)")
print(f"Usted tiene {express} paquete(s) normale(s)")
print(f"Usted tiene {urgente} paquete(s) normale(s)")
