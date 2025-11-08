follow = True
animals = []

while follow:
    print("\n--- MENU ---")
    print("1. Crear un nuevo animal")
    print("2. Listar todos los animales")
    print("3. Borrar un animal por ID (Posición)")
    print("4. Borrar un animal por nombre")
    print("5. Borrar todos los animales")
    print("6. Listar un animal por ID (Posición)")
    print("7. Salir")

    option = int(input("Seleccione una opcion: "))

    # Opción 1: Agregar animales
    if option == 1:
        option1 = True
        while option1:
            animal = input("Nombre del animal: ")
            animals.append(animal)

            question1 = input("¿Desea agregar otro animal? s/n: ")
            if question1.lower() != "s":
                option1 = False

    # Opción 2: Listar
    elif option == 2:
        print(animals)
        

    # Opción 3: Borrar por posición
    elif option == 3:
        option3 = True
        while option3:
            delete = int(input("Posición del animal que quieres borrar: "))
            print(f"Acabas de eliminar {animals[delete]}")
            animals.pop(delete)

            question3 = input("Deseas eliminar por posición otro animal (s/n)?")
            if question3.lower() != "s":
                option3=False



    # Opción 4: Borrar por nombre
    elif option == 4:
        option4 = True
        while option4:
            nameAnimal = input("Nombre del animal que deseas borrar: ")

            if nameAnimal in animals:
                animals.remove(nameAnimal)
                print(f"Acabas de borrar {nameAnimal}")
            else:
                print("Ese animal no existe en la lista")
            question4 = input("Deseas borrar por nombre otro animal? (s/n): ")
            if question4.lower() != "s":
                option4=False



    # Opción 5: Borrar toda la lista
    elif option == 5:
        animals.clear()
        print("Acabas de eliminar la lista")



    # Opción 6: Imprimir animal por ID
    elif option == 6:
        option6=True
        while option6:
            index = int(input("Ingrese la posición que desea imprimir: "))
            print(animals[index])
            question6 = input("Deseas imprimir por posición otro animal? (s/n): ").lower()
            if question6 != "s":
                option6=False

        

    else:
        break
    valor = input("¿Quieres continuar? ")
    if valor.lower() != "si":
        follow = False
