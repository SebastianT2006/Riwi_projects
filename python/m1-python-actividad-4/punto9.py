room=[]
avaible=[]

rooms=int(input("Digite la cantidad de habitaciones que desea ingresar"))
for i in range (1,rooms+1):
    name=input("digite el numero de la habitacion") 
    ocuped=input(f"La habitacion {i} esta ocupada?:(s/n) ").lower()
    room.append([name,ocuped])
    
for i in room:
    
    if i[1] == "n":
        avaible.append(i[0])
print(f"las habitaciones libres son {avaible}")
print(f"de las {rooms} habitaciones hay {len(avaible)} libres y {rooms-len(avaible)} ocupadas")





