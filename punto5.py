student=[]

def prom (name):
    not1=float(input(f"Ingrese la nota 1 del estudiante {name} entre 0.0 a 5.0"))
    not2=float(input(f"Ingrese la nota 2 del estudiante {name} entre 0.0 a 5.0"))
    not3=float(input(f"Ingrese la nota 3 del estudiante {name} entre 0.0 a 5.0"))
    promedio=(not1+not2+not3)/3
    return promedio


students=int(input("Cuantos estudiantes desea ingresar"))
for i in range(1,students+1):
    name=input("ingrese el nombre del estudiante")
    promedio=prom(name)

    student.append([name,promedio])
    
for i in student:
    if i[1] >= 3:
        print(f" el estudiante {i[0]} tuvo un promedio de {i[1]} por lo tanto a aprobado")
    else:
        print(f"el estudiante {i[0]} tuvo un promedio de {i[1]} por lo tanto a reprobo")