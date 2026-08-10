# BASE DE DATOS DEL SISTEMA
estudiantes = {}  # {id: {'nombre': '', 'edad': 0, 'documento': ''}}
materias = {}     # {codigo: {'nombre': ''}}
asignaciones = {} # {id_estudiante: [codigo_materia, codigo_materia, ...]}
notas = {}        # {id_estudiante: {codigo_materia: [{'calif': 0.0, 'porc': 0.0}, ...]}}

def existe_estudiante(estudiante_id):
    """Verifica si un estudiante existe."""
    return estudiante_id in estudiantes

def existe_materia(codigo_materia):
    """Verifica si una materia existe."""
    return codigo_materia in materias

def gestion_estudiantes():
    """Menú y lógica para la gestión de estudiantes."""
    while True:
        print("\n--- 1️⃣ Menú de Gestión de Estudiantes ---")
        print("1. Registrar estudiante")
        print("2. Listar estudiantes")
        print("3. Consultar estudiante por ID")
        print("4. Eliminar estudiante")
        print("5. Volver al menú principal")
        opcion = input("Seleccione una opción: ")

        if opcion == '1':
            registrar_estudiante()
        elif opcion == '2':
            listar_estudiantes()
        elif opcion == '3':
            consultar_estudiante()
        elif opcion == '4':
            eliminar_estudiante()
        elif opcion == '5':
            break
        else:
            print("**Opción inválida. Intente de nuevo.**")

def registrar_estudiante():
    """Registra un nuevo estudiante."""
    print("\n--- Registrar Estudiante ---")
    estudiante_id = input("Ingrese ID del estudiante (único): ")
    if existe_estudiante(estudiante_id):
        print(f"**Error: El ID {estudiante_id} ya está registrado.**")
        return
    nombre = input("Nombre completo: ")
    while True:
        try:
            edad = int(input("Edad: "))
            if edad <= 0:
                 print("**La edad debe ser un número positivo.**")
            else:
                break
        except ValueError:
            print("**Error: La edad debe ser un número entero.**")

    documento = input("Documento de identidad: ")

    estudiantes[estudiante_id] = {
        'nombre': nombre,
        'edad': edad,
        'documento': documento
    }
    print(f"✅ Estudiante '{nombre}' (ID: {estudiante_id}) registrado exitosamente.")

def listar_estudiantes():
    """Lista todos los estudiantes registrados."""
    if not estudiantes:
        print("\n**No hay estudiantes registrados.**")
        return
    print("\n--- Listado de Estudiantes ---")
    for id, data in estudiantes.items():
        print(f"ID: {id}, Nombre: {data['nombre']}, Edad: {data['edad']}, Documento: {data['documento']}")

def consultar_estudiante():
    """Consulta los datos de un estudiante por su ID."""
    estudiante_id = input("Ingrese ID del estudiante a consultar: ")
    if existe_estudiante(estudiante_id):
        data = estudiantes[estudiante_id]
        print(f"\n--- Información del Estudiante ({estudiante_id}) ---")
        print(f"Nombre: {data['nombre']}")
        print(f"Edad: {data['edad']}")
        print(f"Documento: {data['documento']}")
    else:
        print(f"**Error: Estudiante con ID {estudiante_id} no encontrado.**")

def eliminar_estudiante():
    """Elimina un estudiante y sus asignaciones/notas."""
    estudiante_id = input("Ingrese ID del estudiante a eliminar: ")
    if existe_estudiante(estudiante_id):
        nombre = estudiantes[estudiante_id]['nombre']
        del estudiantes[estudiante_id]
        # Limpiar datos relacionados
        if estudiante_id in asignaciones:
            del asignaciones[estudiante_id]
        if estudiante_id in notas:
            del notas[estudiante_id]

        print(f"🗑️ Estudiante '{nombre}' (ID: {estudiante_id}) eliminado exitosamente, junto con sus asignaciones y notas.")
    else:
        print(f"**Error: Estudiante con ID {estudiante_id} no encontrado.**")

def gestion_materias():
    """Menú y lógica para la gestión de materias."""
    while True:
        print("\n--- 2️⃣ Menú de Gestión de Materias ---")
        print("1. Registrar nueva materia")
        print("2. Listar materias")
        print("3. Consultar materia")
        print("4. Eliminar materia")
        print("5. Volver al menú principal")
        opcion = input("Seleccione una opción: ")

        if opcion == '1':
            registrar_materia()
        elif opcion == '2':
            listar_materias()
        elif opcion == '3':
            consultar_materia()
        elif opcion == '4':
            eliminar_materia()
        elif opcion == '5':
            break
        else:
            print("**Opción inválida. Intente de nuevo.**")

def registrar_materia():
    """Registra una nueva materia."""
    print("\n--- Registrar Nueva Materia ---")
    codigo = input("Ingrese Código de la materia (único): ")
    if existe_materia(codigo):
        print(f"**Error: El código {codigo} ya está registrado.**")
        return
    nombre = input("Nombre de la materia: ")
    materias[codigo] = {'nombre': nombre}
    print(f"✅ Materia '{nombre}' (Código: {codigo}) registrada exitosamente.")

def listar_materias():
    """Lista todas las materias registradas."""
    if not materias:
        print("\n**No hay materias registradas.**")
        return
    print("\n--- Listado de Materias ---")
    for codigo, data in materias.items():
        print(f"Código: {codigo}, Nombre: {data['nombre']}")

def consultar_materia():
    """Consulta una materia por su código."""
    codigo = input("Ingrese Código de la materia a consultar: ")
    if existe_materia(codigo):
        print(f"\n--- Información de la Materia ({codigo}) ---")
        print(f"Nombre: {materias[codigo]['nombre']}")
    else:
        print(f"**Error: Materia con código {codigo} no encontrada.**")

def eliminar_materia():
    """Elimina una materia y sus asignaciones/notas."""
    codigo = input("Ingrese Código de la materia a eliminar: ")
    if existe_materia(codigo):
        nombre = materias[codigo]['nombre']
        del materias[codigo]
        
        # Limpiar asignaciones: eliminar el código de todas las listas de estudiantes
        for est_id in list(asignaciones.keys()):
            if codigo in asignaciones[est_id]:
                asignaciones[est_id].remove(codigo)
            if not asignaciones[est_id]: # Si el estudiante se queda sin materias, se puede eliminar la clave
                del asignaciones[est_id]
        
        # Limpiar notas: eliminar el código de materia de la lista de notas de cada estudiante
        for est_id in list(notas.keys()):
            if codigo in notas[est_id]:
                del notas[est_id][codigo]
            if not notas[est_id]:
                del notas[est_id]

        print(f"🗑️ Materia '{nombre}' (Código: {codigo}) eliminada exitosamente, junto con sus asignaciones y notas.")
    else:
        print(f"**Error: Materia con código {codigo} no encontrada.**")

def gestion_asignaciones():
    """Menú y lógica para la gestión de asignaciones."""
    while True:
        print("\n--- 3️⃣ Menú de Asignaciones ---")
        print("1. Asignar materia a estudiante")
        print("2. Ver materias de un estudiante")
        print("3. Ver estudiantes por materia")
        print("4. Quitar materia a un estudiante")
        print("5. Volver al menú principal")
        opcion = input("Seleccione una opción: ")

        if opcion == '1':
            asignar_materia()
        elif opcion == '2':
            ver_materias_estudiante()
        elif opcion == '3':
            ver_estudiantes_por_materia()
        elif opcion == '4':
            quitar_materia()
        elif opcion == '5':
            break
        else:
            print("**Opción inválida. Intente de nuevo.**")

def asignar_materia():
    """Asigna una materia a un estudiante."""
    estudiante_id = input("Ingrese ID del estudiante: ")
    codigo_materia = input("Ingrese Código de la materia a asignar: ")

    if not existe_estudiante(estudiante_id):
        print(f"**Error: Estudiante con ID {estudiante_id} no existe.**")
        return
    if not existe_materia(codigo_materia):
        print(f"**Error: Materia con código {codigo_materia} no existe.**")
        return

    # Inicializar la lista si es la primera asignación
    if estudiante_id not in asignaciones:
        asignaciones[estudiante_id] = []

    # Verificar si ya está asignada
    if codigo_materia in asignaciones[estudiante_id]:
        print(f"**Error: La materia {codigo_materia} ya está asignada al estudiante.**")
        return

    # Asignar
    asignaciones[estudiante_id].append(codigo_materia)
    print(f"✅ Materia '{materias[codigo_materia]['nombre']}' asignada a '{estudiantes[estudiante_id]['nombre']}'.")

def ver_materias_estudiante():
    """Muestra todas las materias inscritas por un estudiante."""
    estudiante_id = input("Ingrese ID del estudiante: ")

    if not existe_estudiante(estudiante_id):
        print(f"**Error: Estudiante con ID {estudiante_id} no existe.**")
        return

    if estudiante_id not in asignaciones or not asignaciones[estudiante_id]:
        print(f"**El estudiante '{estudiantes[estudiante_id]['nombre']}' no tiene materias asignadas.**")
        return

    print(f"\n--- Materias de '{estudiantes[estudiante_id]['nombre']}' ({estudiante_id}) ---")
    for codigo in asignaciones[estudiante_id]:
        print(f"- [{codigo}] {materias[codigo]['nombre']}")

def ver_estudiantes_por_materia():
    """Muestra qué estudiantes están inscritos en una materia."""
    codigo_materia = input("Ingrese Código de la materia: ")

    if not existe_materia(codigo_materia):
        print(f"**Error: Materia con código {codigo_materia} no existe.**")
        return

    estudiantes_inscritos = []
    for est_id, codigos in asignaciones.items():
        if codigo_materia in codigos:
            estudiantes_inscritos.append(est_id)

    if not estudiantes_inscritos:
        print(f"**Nadie está inscrito en la materia '{materias[codigo_materia]['nombre']}'.**")
        return

    print(f"\n--- Estudiantes en '{materias[codigo_materia]['nombre']}' ({codigo_materia}) ---")
    for est_id in estudiantes_inscritos:
        print(f"- [ID: {est_id}] {estudiantes[est_id]['nombre']}")

def quitar_materia():
    """Retira una materia a un estudiante y elimina sus notas."""
    estudiante_id = input("Ingrese ID del estudiante: ")
    codigo_materia = input("Ingrese Código de la materia a quitar: ")

    if not existe_estudiante(estudiante_id) or not existe_materia(codigo_materia):
        print("**Error: ID de estudiante o código de materia no válido.**")
        return

    if estudiante_id in asignaciones and codigo_materia in asignaciones[estudiante_id]:
        asignaciones[estudiante_id].remove(codigo_materia)
        
        # Eliminar las notas asociadas
        if estudiante_id in notas and codigo_materia in notas[estudiante_id]:
            del notas[estudiante_id][codigo_materia]

        print(f"🗑️ Materia '{materias[codigo_materia]['nombre']}' quitada a '{estudiantes[estudiante_id]['nombre']}', y sus notas eliminadas.")
    else:
        print("**Error: La materia no estaba asignada a este estudiante.**")
def gestion_notas():
    """Menú y lógica para la gestión de notas."""
    while True:
        print("\n--- 4️⃣ Menú de Notas y Calificaciones ---")
        print("1. Registrar nota para un estudiante")
        print("2. Ver notas por materia")
        print("3. Ver promedio de un estudiante")
        print("4. Eliminar una nota")
        print("5. Volver al menú principal")
        opcion = input("Seleccione una opción: ")

        if opcion == '1':
            registrar_nota()
        elif opcion == '2':
            ver_notas_por_materia()
        elif opcion == '3':
            ver_promedio_estudiante()
        elif opcion == '4':
            eliminar_nota()
        elif opcion == '5':
            break
        else:
            print("**Opción inválida. Intente de nuevo.**")

def registrar_nota():
    """Registra una nota para un estudiante en una materia."""
    estudiante_id = input("Ingrese ID del estudiante: ")
    codigo_materia = input("Ingrese Código de la materia: ")

    if not existe_estudiante(estudiante_id) or not existe_materia(codigo_materia):
        print("**Error: ID de estudiante o código de materia no válido.**")
        return
    
    # Validar asignación
    if estudiante_id not in asignaciones or codigo_materia not in asignaciones[estudiante_id]:
        print(f"**Error: La materia {codigo_materia} no está asignada al estudiante {estudiante_id}.**")
        return

    try:
        calificacion = float(input("Ingrese Calificación (ej. 4.5): "))
        if not (0.0 <= calificacion <= 5.0):
            print("**Error: La calificación debe estar entre 0.0 y 5.0.**")
            return
            
        porcentaje = float(input("Ingrese Porcentaje/Ponderación (ej. 30 para 30%): "))
        if not (0.0 < porcentaje <= 100.0):
            print("**Error: El porcentaje debe ser mayor a 0 y menor o igual a 100.**")
            return
            
    except ValueError:
        print("**Error: Calificación y Porcentaje deben ser números.**")
        return

    # Inicializar estructuras si es necesario
    if estudiante_id not in notas:
        notas[estudiante_id] = {}
    if codigo_materia not in notas[estudiante_id]:
        notas[estudiante_id][codigo_materia] = []
        
    # Verificar que el porcentaje total no exceda 100%
    porcentaje_actual = sum(n['porc'] for n in notas[estudiante_id][codigo_materia])
    if porcentaje_actual + porcentaje > 100.0:
        print(f"**Error: El porcentaje total ({porcentaje_actual + porcentaje}%) excede el 100%.**")
        return

    # Registrar
    notas[estudiante_id][codigo_materia].append({'calif': calificacion, 'porc': porcentaje})
    print(f"✅ Nota {calificacion} con ponderación {porcentaje}% registrada para {estudiantes[estudiante_id]['nombre']} en {materias[codigo_materia]['nombre']}.")

def ver_notas_por_materia():
    """Muestra todas las notas registradas para una materia."""
    codigo_materia = input("Ingrese Código de la materia: ")

    if not existe_materia(codigo_materia):
        print(f"**Error: Materia con código {codigo_materia} no existe.**")
        return

    print(f"\n--- Notas registradas en '{materias[codigo_materia]['nombre']}' ---")
    encontradas = False
    
    for est_id, materias_notas in notas.items():
        if codigo_materia in materias_notas:
            encontradas = True
            nombre_est = estudiantes[est_id]['nombre']
            print(f"Estudiante: {nombre_est} (ID: {est_id})")
            
            for i, nota in enumerate(materias_notas[codigo_materia], 1):
                print(f"  - Nota {i}: {nota['calif']:.2f} ({nota['porc']:.1f}%)")
    
    if not encontradas:
        print("**No hay notas registradas para esta materia.**")

def calcular_promedio_final(estudiante_id):
    """Calcula el promedio final ponderado de un estudiante."""
    if estudiante_id not in notas:
        return 0.0, {}

    promedios_materia = {}
    for codigo_materia, lista_notas in notas[estudiante_id].items():
        sum_ponderada = 0.0
        sum_porcentajes = 0.0
        
        for nota in lista_notas:
            sum_ponderada += nota['calif'] * nota['porc']
            sum_porcentajes += nota['porc']
        
        # Calcular promedio por materia (si hay porcentaje registrado)
        if sum_porcentajes > 0:
            promedio_materia = sum_ponderada / 100.0
            promedios_materia[codigo_materia] = {
                'promedio': promedio_materia,
                'porcentaje_cubierto': sum_porcentajes
            }

    # El promedio general final es la suma de los promedios ponderados de cada materia
    # Para este diseño, simplemente sumamos los promedios de todas las materias.
    # Nota: Un sistema real requeriría ponderar las materias (ej. 3 créditos vs 6 créditos).
    
    if not promedios_materia:
        return 0.0, {}

    promedio_general = sum(data['promedio'] for data in promedios_materia.values()) / len(promedios_materia)
    return promedio_general, promedios_materia

def ver_promedio_estudiante():
    """Muestra el promedio general de un estudiante."""
    estudiante_id = input("Ingrese ID del estudiante: ")

    if not existe_estudiante(estudiante_id):
        print(f"**Error: Estudiante con ID {estudiante_id} no existe.**")
        return

    promedio_final, promedios_materia = calcular_promedio_final(estudiante_id)

    print(f"\n--- Promedio de '{estudiantes[estudiante_id]['nombre']}' ---")
    if promedio_final == 0.0 and not promedios_materia:
        print("**No hay notas suficientes registradas para calcular un promedio.**")
        return

    print(f"**PROMEDIO GENERAL: {promedio_final:.2f}**")
    print("\nDetalle por Materia:")
    for codigo, data in promedios_materia.items():
        nombre_materia = materias[codigo]['nombre']
        promedio = data['promedio']
        cobertura = data['porcentaje_cubierto']
        
        estado = ""
        if promedio >= 3.0:
            estado = " (Aprobado)"
        elif promedio > 0.0:
            estado = " (Reprobado)"
            
        print(f"  - {nombre_materia} [{codigo}]: {promedio:.2f} (Cobertura: {cobertura:.1f}%)" + estado)

def eliminar_nota():
    """Elimina una nota específica de un estudiante en una materia."""
    estudiante_id = input("Ingrese ID del estudiante: ")
    codigo_materia = input("Ingrese Código de la materia: ")

    if not existe_estudiante(estudiante_id) or not existe_materia(codigo_materia):
        print("**Error: ID de estudiante o código de materia no válido.**")
        return

    if estudiante_id not in notas or codigo_materia not in notas[estudiante_id] or not notas[estudiante_id][codigo_materia]:
        print("**No hay notas registradas para eliminar en esta materia/estudiante.**")
        return
    
    print(f"\n--- Notas de {estudiantes[estudiante_id]['nombre']} en {materias[codigo_materia]['nombre']} ---")
    lista_notas = notas[estudiante_id][codigo_materia]
    for i, nota in enumerate(lista_notas):
        print(f"{i + 1}. Calificación: {nota['calif']:.2f}, Ponderación: {nota['porc']:.1f}%")
        
    try:
        indice_eliminar = int(input("Ingrese el número de la nota a eliminar (1, 2, ...): ")) - 1
        
        if 0 <= indice_eliminar < len(lista_notas):
            nota_eliminada = lista_notas.pop(indice_eliminar)
            print(f"🗑️ Nota {nota_eliminada['calif']:.2f} ({nota_eliminada['porc']:.1f}%) eliminada exitosamente.")
            
            # Limpiar estructura si la lista de notas queda vacía
            if not notas[estudiante_id][codigo_materia]:
                del notas[estudiante_id][codigo_materia]
            if not notas[estudiante_id]:
                del notas[estudiante_id]
        else:
            print("**Error: Opción de nota no válida.**")
    except ValueError:
        print("**Error: Debe ingresar un número entero.**")

def reportes_estadisticas():
    """Menú y lógica para reportes y estadísticas."""
    while True:
        print("\n--- 5️⃣ Menú de Reportes y Estadísticas ---")
        print("1. Promedios detallados por estudiante")
        print("2. Estudiante con mejor promedio")
        print("3. Porcentaje de aprobación del grupo")
        print("4. Promedio general del grupo")
        print("5. Ranking de estudiantes")
        print("6. Volver al menú principal")
        opcion = input("Seleccione una opción: ")

        if opcion == '1':
            reporte_promedios_detallados()
        elif opcion == '2':
            reporte_mejor_promedio()
        elif opcion == '3':
            reporte_porcentaje_aprobacion()
        elif opcion == '4':
            reporte_promedio_general_grupo()
        elif opcion == '5':
            reporte_ranking_estudiantes()
        elif opcion == '6':
            break
        else:
            print("**Opción inválida. Intente de nuevo.**")

def obtener_promedios_todos():
    """Calcula el promedio general de todos los estudiantes."""
    resultados = []
    for est_id in estudiantes:
        promedio_final, _ = calcular_promedio_final(est_id)
        if promedio_final > 0.0:
            resultados.append({
                'id': est_id,
                'nombre': estudiantes[est_id]['nombre'],
                'promedio': promedio_final
            })
    return resultados

def reporte_promedios_detallados():
    """Muestra el promedio general de cada estudiante."""
    resultados = obtener_promedios_todos()
    if not resultados:
        print("\n**No hay promedios calculables.**")
        return

    print("\n--- 1. Promedios Detallados por Estudiante ---")
    for res in resultados:
        print(f"ID: {res['id']} | Nombre: {res['nombre']} | Promedio: {res['promedio']:.2f}")

def reporte_mejor_promedio():
    """Encuentra al estudiante con el promedio más alto."""
    resultados = obtener_promedios_todos()
    if not resultados:
        print("\n**No hay promedios calculables.**")
        return

    mejor_estudiante = max(resultados, key=lambda x: x['promedio'])
    
    print("\n--- 2. Estudiante con Mejor Promedio ---")
    print(f"🥇 Estudiante: {mejor_estudiante['nombre']} (ID: {mejor_estudiante['id']})")
    print(f"   Promedio: **{mejor_estudiante['promedio']:.2f}**")

def reporte_porcentaje_aprobacion():
    """Calcula el porcentaje de aprobación (Promedio General >= 3.0) del grupo."""
    resultados = obtener_promedios_todos()
    if not resultados:
        print("\n**No hay promedios calculables.**")
        return

    total_estudiantes_con_notas = len(resultados)
    aprobados = sum(1 for res in resultados if res['promedio'] >= 3.0)
    
    porcentaje = (aprobados / total_estudiantes_con_notas) * 100.0 if total_estudiantes_con_notas > 0 else 0.0

    print("\n--- 3. Porcentaje de Aprobación del Grupo ---")
    print(f"Total de estudiantes con notas: {total_estudiantes_con_notas}")
    print(f"Estudiantes aprobados (>= 3.0): {aprobados}")
    print(f"**Porcentaje de Aprobación: {porcentaje:.2f}%**")

def reporte_promedio_general_grupo():
    """Calcula el promedio general de todos los promedios de los estudiantes."""
    resultados = obtener_promedios_todos()
    if not resultados:
        print("\n**No hay promedios calculables.**")
        return

    suma_promedios = sum(res['promedio'] for res in resultados)
    promedio_general = suma_promedios / len(resultados) if resultados else 0.0

    print("\n--- 4. Promedio General del Grupo ---")
    print(f"**Promedio General de todos los estudiantes: {promedio_general:.2f}**")
    print(f"(Basado en {len(resultados)} estudiantes con notas registradas)")

def reporte_ranking_estudiantes():
    """Muestra un ranking de estudiantes ordenado por promedio (de mayor a menor)."""
    resultados = obtener_promedios_todos()
    if not resultados:
        print("\n**No hay promedios calculables.**")
        return

    # Ordenar por promedio de forma descendente
    ranking = sorted(resultados, key=lambda x: x['promedio'], reverse=True)

    print("\n--- 5. Ranking de Estudiantes (Mejor Desempeño Primero) ---")
    for i, res in enumerate(ranking, 1):
        print(f"**#{i}** | Promedio: {res['promedio']:.2f} | Nombre: {res['nombre']} (ID: {res['id']})")

def menu_principal():
    """Menú principal del sistema académico."""
    while True:
        print("\n==============================================")
        print("====== SISTEMA ACADÉMICO - MENÚ PRINCIPAL =====")
        print("==============================================")
        print("1. Gestión de Estudiantes")
        print("2. Gestión de Materias")
        print("3. Asignaciones (Estudiante ↔ Materias)")
        print("4. Notas y Calificaciones")
        print("5. Reportes y Estadísticas")
        print("6. Salir")
        
        opcion = input("Seleccione una opción: ")

        if opcion == '1':
            gestion_estudiantes()
        elif opcion == '2':
            gestion_materias()
        elif opcion == '3':
            gestion_asignaciones()
        elif opcion == '4':
            gestion_notas()
        elif opcion == '5':
            reportes_estadisticas()
        elif opcion == '6':
            print("👋 Gracias por usar el Sistema de Gestión Académica. ¡Hasta pronto!")
            break
        else:
            print("**Opción inválida. Por favor, seleccione una opción del 1 al 6.**")

# Iniciar el programa
if __name__ == "__main__":
    menu_principal()