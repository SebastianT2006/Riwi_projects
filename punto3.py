def gym ():
    while True:
        day=int(input(f" cuantos dias asistio en la semana {i} :"))
        if day >=5 and day <=8:
            points=10
            print(f"en la semana {i} tuvo {points} Felicidades")
        elif day == 4 or day ==3:
            points=5
            print(f"en la semana {i} tuvo {points} Felicidades")
        elif day <3 and day>=0:
            points=2
            print(f"en la semana {i} tuvo {points} Felicidades")
        else:
            print("ERROR,datos mal ingresados")
            continue
        return points

week=int(input("Digite cuantas semanas desea ingresar: "))
tpoints=0

for i in range (1,week+1):
    points=gym()
    tpoints +=points
print(f"Felicidades, conseguiste {tpoints} puntos")
