songs=[]
repList=[]
quant = int(input("ingrese cuantas canciones desea ingresar"))

for i in range (1, quant+1):
    genre = input(f"Ingrese el genero de musica {i}")
    songs.append(genre)

for a in songs:
    if songs.count(a)>1:
        repList.append(a)
    
repetidos = set(songs)
print(repetidos)
print(f"{set(repList)}")

