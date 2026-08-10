# valo=0.0
# sumatoria=0.0
# cant=int(input("ingrese la cantidad de facturas"))
# for i in range(1, cant+1):
#     client = {}
#     client ['cliente'] = input(f"ingrese el nombre del cliente {i}")
#     client ['valor'] = float(input(f"ingrese el valor del cliente {i}"))
#     client ['tipo'] = input(f"ingrese el tipo del cliente 1.normal 2.premium {i}").lower()

#     if client ['tipo'] == "normal" or client ['tipo'] == "1":
#         valo=client['valor']*0.95
#         print(f"El cliente {i} tiene una factura total a {valo}")
#     elif client ['tipo'] == "premium" or client ['tipo'] == "2":
#         valo=client['valor']*0.90
#         print(f"El cliente {i} tiene una factura total a {valo}")
#     sumatoria+=valo
# print(f"el valor total de las facturas es de {sumatoria}")

bill=[]
value_total=0.0
value2=0.0
cant=int(input("ingrese la cantidad de facturas"))
for i in range(cant):
    costumer=input(f"ingrese el nombre del cliente {i}")
    value=float(input(f"ingrese el valor del cliente {i}"))
    status=input(f"ingrese el tipo del cliente 1.normal 2.premium {i}").lower()
    bill.append([costumer,value,status])

for i in bill:
    if i[2]=="normal" or i[2]=="1":
        value2=i[1]*0.95
    elif i[2]=="premium" or i[2]=="2":
        value2=i[1]*0.90
    value_total+=value2
print(f"El costo total de las facturas es: {value_total}")
