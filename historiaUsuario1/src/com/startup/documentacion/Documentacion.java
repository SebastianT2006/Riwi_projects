package com.startup.documentacion;

public class Documentacion {
        public static void documentacion(){
        String text = """
        Diferencias principales entre Java 8 y Java 17/21

        1. Versión y soporte

        Java 8 (2014): Muy usado, soporte extendido, pero ya antiguo.
        Java 17 (2021): LTS (soporte a largo plazo), moderno y estable.
        Java 21 (2023): LTS más reciente, con nuevas mejoras y características.

        2. Sintaxis y lenguaje

        Java 8: Introdujo lambdas y streams.
        Java 17/21: Añade mejoras como:
        var (tipado inferido)
        switch mejorado
        records (clases más simples)
        pattern matching (comparaciones más potentes)

        3. Programación funcional

        Java 8: Streams básicos.
        Java 17/21: Streams mejorados y nuevas APIs más eficientes.

        4. Manejo de clases

        Java 8: Clases tradicionales (mucho código boilerplate).
        Java 17/21:
        records (menos código)
        sealed classes (control de herencia)

        5. Rendimiento

        Java 8: Buen rendimiento, pero más limitado.
        Java 17/21: Mejor optimización, menor uso de memoria y mejor GC (ZGC, Shenandoah).

        6. Concurrencia

        Java 8: Threads tradicionales.
        Java 21:
        Virtual Threads (Project Loom) → manejo masivo de hilos más fácil y eficiente.

        7. Seguridad

        Java 8: Menos actualizaciones recientes.
        Java 17/21: Mejoras constantes en seguridad y eliminación de APIs obsoletas.

        8. Modularidad

        Java 8: Sin sistema de módulos.
        Java 9+: (incluye 17/21) → sistema de módulos (Project Jigsaw).
        """;
        System.out.println(text);
        }

    
}
