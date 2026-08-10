import csv
cont=0

while True:
    gmail=input("ingrese el usuario")
    password=input("Ingrese la contraseña")
    with open ("login.csv", "r" ) as archivo:
        lector= csv.reader(archivo)    
        for i in lector:
            if gmail==i[1] and password==i[2]:
                encontrado=True
                break
            else:
                encontrado=False


        if encontrado==True:
            print(f"bienvenido usuario {i[0]} ")
            break 
        else:
            print("contraseña o usuario incorrecto")
            cont+=1
    if cont==3:
        print("muchos intentos, se cerrara el programa")
        break



