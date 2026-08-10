import csv

# ---------------------------------------------------------
# 4. GUARDAR CSV
# ---------------------------------------------------------
def guardar_csv(inventario, ruta, incluir_header=True):
    if not inventario:
        print("❌ El inventario está vacío. No se puede guardar.")
        return

    try:
        with open(ruta, "w", newline="", encoding="utf-8") as archivo:
            columnas = ["nombre", "precio", "cantidad"]
            writer = csv.DictWriter(archivo, fieldnames=columnas)

            if incluir_header:
                writer.writeheader()

            for p in inventario:
                writer.writerow({
                    "nombre": p["nombre"],
                    "precio": p["precio"],
                    "cantidad": p["cantidad"]
                })

        print(f"✔ Inventario guardado en: {ruta}")

    except PermissionError:
        print("❌ Error: No tienes permisos para escribir en ese archivo.")
    except Exception as e:
        print(f"❌ Error inesperado al guardar: {e}")


# ---------------------------------------------------------
# 5. CARGAR CSV
# ---------------------------------------------------------
def cargar_csv(ruta):
    inventario_cargado = []
    filas_invalidas = 0

    try:
        with open(ruta, "r", encoding="utf-8") as archivo:
            reader = csv.reader(archivo)

            # Validar encabezado
            encabezado = next(reader, None)
            if encabezado != ["nombre", "precio", "cantidad"]:
                print("❌ Encabezado inválido. Se esperaba: nombre,precio,cantidad")
                return None, 0

            # Leer filas
            for fila in reader:
                if len(fila) != 3:
                    filas_invalidas += 1
                    continue

                nombre, precio, cantidad = fila

                try:
                    precio = float(precio)
                    cantidad = int(cantidad)

                    if precio < 0 or cantidad < 0:
                        filas_invalidas += 1
                        continue

                    inventario_cargado.append({
                        "nombre": nombre,
                        "precio": precio,
                        "cantidad": cantidad
                    })

                except ValueError:
                    filas_invalidas += 1

        return inventario_cargado, filas_invalidas

    except FileNotFoundError:
        print("❌ Error: El archivo no existe.")
    except UnicodeDecodeError:
        print("❌ Error de codificación al leer el archivo.")
    except Exception as e:
        print(f"❌ Error inesperado al cargar: {e}")

    return None, 0


# ---------------------------------------------------------
# FUSIÓN O REEMPLAZO DEL INVENTARIO (LÓGICA DEL PUNTO 5)
# ---------------------------------------------------------
def aplicar_carga(inventario_actual, inventario_nuevo):
    if inventario_nuevo is None:
        print("❌ No se pudo cargar el inventario.")
        return inventario_actual

    print("\n¿Sobrescribir inventari  o actual? (S/N)")
    eleccion = input("> ").strip().upper()

    if eleccion == "S":
        print("✔ Inventario sobrescrito.")
        return inventario_nuevo

    # -------------------- FUSIÓN --------------------
    print("🔄 Modo fusión activado (por defecto):")
    print(" - Si un producto existe, la cantidad se SUMA.")
    print(" - Si el precio difiere, se actualiza al nuevo precio.\n")

    inventario_dict = {p["nombre"]: p for p in inventario_actual}

    for nuevo in inventario_nuevo:
        nombre = nuevo["nombre"]

        if nombre in inventario_dict:
            inventario_dict[nombre]["cantidad"] += nuevo["cantidad"]
            inventario_dict[nombre]["precio"] = nuevo["precio"]  # política por defecto
        else:
            inventario_dict[nombre] = nuevo

    print("✔ Inventarios fusionados correctamente.")
    return list(inventario_dict.values())
