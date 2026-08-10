peli=[]

cant=int(input("Ingrese la cantidad de peliculas"))
for i in range(cant):
    movie={}
    movie['large'] = int(input("Ingrese la duracion de la peli"))
    peli.append(movie)

for a in (peli):
    if a['large'] <= 100:
        print("La pelicula es corta")
    elif a['large']>100 and a['large']<=150:
        print("La pelicula es mediana")
    else:
        print("La pelicula es larga")