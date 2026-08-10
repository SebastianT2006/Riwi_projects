empleados=[]
cant_emp=int(input("Digite la cantidad de empleados: "))
for i in range (cant_emp):
    name=input("digite el nombre del empleados: ")
    sells1=int(input(f"Digite valor de la venta  realizadas en en mes por el empleado {name}: "))
    sells2=int(input(f"Digite valor de la venta 2 realizadas en en mes {name}: "))
    sells3=int(input(f"Digite valor de la venta 3 realizadas en en mes {name}: "))
    prom=(sells1+sells2+sells3)/3
    empleados.append([name,sells1,sells2,sells3,prom])

for i in empleados:
    if i[4] >= 6:
        print(f"{i[0]} excelente")
    elif i[4]>=3 and i[4]<=5.9:
        print(f"{i[0]} bien")
    elif i[4]<3:
        print(f"{i[0]} bajo rendimiento")