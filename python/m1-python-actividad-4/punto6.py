cost_hour=20000
cost_part=50000
car=[]
cant_car = int(input("Ingrese la cantidad de vehiculos que desea ingresar: "))
for i in range(1,cant_car+1):
    hours_work=int(input(f"ingrese la cantidad de horas trabajadas en el auto {i}"))
    parts=int(input(f"Ingrese la cantidad de piezas cambiados del vehiculo {i}"))
    car.append([hours_work,parts])

for i in car:
    if i[0]>10 or i[1]>4:
        print(f"el costo total del vehiculo es igual {((cost_hour*i[0])+(cost_part*i[1]))} es clasificado como complejo")
else:
    print(f"el costo total del vehiculo es igual {((cost_hour*i[0])+(cost_part*i[1]))} es clasificado como no complejo")